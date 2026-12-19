(() => {
  "use strict";

  const state = {
    banks: [],
    accounts: [],
    activity: [],
    bankPage: 0,
    bankPageMode: false,
    bankTotalPages: 0,
  };

  const tabMeta = {
    dashboard: {
      title: "Dashboard",
      subtitle: "Overview of banks, customer accounts, and live balances",
    },
    banks: {
      title: "Banks",
      subtitle: "Register, search, paginate, sort, and manage bank branches",
    },
    accounts: {
      title: "Accounts",
      subtitle: "Open accounts, filter by criteria, sort, and perform quick transactions",
    },
    transactions: {
      title: "Transactions",
      subtitle: "Deposit, withdraw, and execute atomic transfers between accounts",
    },
    addresses: {
      title: "Addresses",
      subtitle: "Search branch addresses by ID, bank, city, or street and update details",
    },
  };

  // ---------- Helpers ----------
  const $ = (id) => document.getElementById(id);

  function escapeHtml(val) {
    if (val === null || val === undefined) return "";
    return String(val)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function formatINR(amount) {
    const num = Number(amount || 0);
    return new Intl.NumberFormat("en-IN", {
      style: "currency",
      currency: "INR",
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(num);
  }

  function toast(message, type = "info", title = "") {
    const stack = $("toastContainer");
    const el = document.createElement("div");
    el.className = `toast ${type}`;
    el.innerHTML = `${title ? `<div class="toast-title">${escapeHtml(title)}</div>` : ""}<div>${escapeHtml(message)}</div>`;
    stack.appendChild(el);
    setTimeout(() => {
      el.remove();
    }, 4500);
  }

  function addActivity(kind, message, ok = true) {
    state.activity.unshift({
      kind,
      message,
      ok,
      time: new Date().toLocaleTimeString(),
    });
    if (state.activity.length > 30) state.activity.pop();
    renderActivity();
  }

  async function api(path, options = {}) {
    const fetchOpts = {
      method: options.method || "GET",
      headers: {},
    };
    if (options.body !== undefined) {
      fetchOpts.headers["Content-Type"] = "application/json";
      fetchOpts.body = JSON.stringify(options.body);
    }

    let resp;
    try {
      resp = await fetch(path, fetchOpts);
    } catch (err) {
      setApiStatus(false, "API Offline");
      throw new Error("Network error: could not reach backend server.");
    }

    let payload = null;
    try {
      payload = await resp.json();
    } catch {
      payload = null;
    }

    if (!resp.ok) {
      const msg = (payload && payload.message) || `Request failed (HTTP ${resp.status})`;
      const error = new Error(msg);
      error.status = resp.status;
      throw error;
    }

    setApiStatus(true, "API Connected");
    return payload;
  }

  function setApiStatus(online, text) {
    const pill = $("apiStatusPill");
    pill.classList.remove("online", "offline");
    pill.classList.add(online ? "online" : "offline");
    $("apiStatusText").textContent = text;
  }

  function openModal(id) {
    $(id).hidden = false;
  }

  function closeModal(id) {
    $(id).hidden = true;
  }

  let confirmResolver = null;

  function confirmDialog({ title = "Confirm Action", message, okText = "Delete" }) {
    $("confirmModalTitle").textContent = title;
    $("confirmModalMessage").textContent = message;
    $("confirmModalOkBtn").textContent = okText;
    openModal("confirmModal");
    return new Promise((resolve) => {
      confirmResolver = resolve;
    });
  }

  function settleConfirm(result) {
    if (confirmResolver) {
      const fn = confirmResolver;
      confirmResolver = null;
      fn(result);
    }
    closeModal("confirmModal");
  }

  async function withBusy(form, fn) {
    const btn = form.querySelector('button[type="submit"]');
    const originalText = btn ? btn.textContent : "";
    if (btn) {
      btn.disabled = true;
      btn.textContent = "Processing...";
    }
    try {
      await fn();
    } finally {
      if (btn) {
        btn.disabled = false;
        btn.textContent = originalText;
      }
    }
  }

  function updateTransactionHints() {
    const byId = (id) => state.accounts.find((a) => String(a.accountID) === String(id));
    const fmtHint = (acc, showMin = false) => {
      if (!acc) return "";
      const minBal = acc.accountType === "zeroBalance" ? 0 : 1500;
      const maxOut = Math.max(0, Number(acc.balance) - minBal);
      return showMin
        ? `Available: ${formatINR(acc.balance)} · Max usable: ${formatINR(maxOut)} (min ${formatINR(minBal)})`
        : `Current balance: ${formatINR(acc.balance)} (${acc.accountType})`;
    };

    $("depositBalanceHint").textContent = fmtHint(byId($("depositAccountId").value), false);
    $("withdrawBalanceHint").textContent = fmtHint(byId($("withdrawAccountId").value), true);
    $("transferSenderHint").textContent = fmtHint(byId($("transferSenderId").value), true);
    $("transferReceiverHint").textContent = fmtHint(byId($("transferReceiverId").value), false);
  }

  // ---------- Navigation ----------
  function switchTab(tab) {
    document.querySelectorAll(".nav-item").forEach((b) => {
      b.classList.toggle("active", b.dataset.tab === tab);
    });
    document.querySelectorAll(".tab-panel").forEach((p) => {
      p.classList.toggle("active", p.id === `tab-${tab}`);
    });
    const meta = tabMeta[tab] || tabMeta.dashboard;
    $("pageTitle").textContent = meta.title;
    $("pageSubtitle").textContent = meta.subtitle;
    $("sidebar").classList.remove("open");
  }

  // ---------- Data Loading ----------
  async function loadAllData(showToastOnError = true) {
    try {
      const [banksRes, accsRes] = await Promise.all([api("/bank/all"), api("/acc/all")]);
      state.banks = Array.isArray(banksRes.data) ? banksRes.data : [];
      state.accounts = Array.isArray(accsRes.data) ? accsRes.data : [];
      state.bankPageMode = false;
      $("bankPager").hidden = true;
      renderAll();
    } catch (err) {
      if (showToastOnError) toast(err.message, "error", "Failed to load data");
    }
  }

  function renderAll() {
    renderDashboard();
    renderBanksTable(state.banks);
    renderAccountsTable(state.accounts);
    renderAddressesTable(extractBankAddresses(state.banks));
    populateAccountSelects();
    populateBankSelects();
  }

  function extractBankAddresses(banks) {
    return banks
      .filter((b) => b.address)
      .map((b) => ({
        ...b.address,
        bankId: b.bankId,
        bankName: b.bankName,
      }));
  }

  // ---------- Rendering ----------
  function renderDashboard() {
    const totalBalance = state.accounts.reduce((sum, a) => sum + Number(a.balance || 0), 0);
    const zeroCount = state.accounts.filter((a) => a.accountType === "zeroBalance").length;

    $("kpiBanks").textContent = state.banks.length;
    $("kpiAccounts").textContent = state.accounts.length;
    $("kpiBalance").textContent = formatINR(totalBalance);
    $("kpiZeroBalance").textContent = zeroCount;

    if (state.banks.length === 0) {
      $("dashBanksWrap").innerHTML = `<div class="empty-state">No banks registered yet. Click <strong>+ New Bank</strong> to add one.</div>`;
    } else {
      const rows = state.banks
        .slice(0, 5)
        .map(
          (b) => `
          <tr>
            <td><strong>${escapeHtml(b.bankName)}</strong><br><span class="hint">${escapeHtml(b.branchName)}</span></td>
            <td class="mono">${escapeHtml(b.ifsc)}</td>
            <td>${escapeHtml(b.address ? b.address.city : "—")}</td>
          </tr>`
        )
        .join("");
      $("dashBanksWrap").innerHTML = `
        <table>
          <thead><tr><th>Bank / Branch</th><th>IFSC</th><th>City</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>`;
    }

    if (state.accounts.length === 0) {
      $("dashAccountsWrap").innerHTML = `<div class="empty-state">No accounts opened yet. Click <strong>+ New Account</strong> after registering a bank.</div>`;
    } else {
      const rows = state.accounts
        .slice(0, 5)
        .map(
          (a) => `
          <tr>
            <td><strong>${escapeHtml(a.accountHolderName)}</strong><br><span class="hint mono">#${escapeHtml(a.accountNumber)}</span></td>
            <td><span class="type-pill ${escapeHtml(a.accountType)}">${escapeHtml(a.accountType)}</span></td>
            <td class="num">${formatINR(a.balance)}</td>
          </tr>`
        )
        .join("");
      $("dashAccountsWrap").innerHTML = `
        <table>
          <thead><tr><th>Holder / Account #</th><th>Type</th><th>Balance</th></tr></thead>
          <tbody>${rows}</tbody>
        </table>`;
    }
  }

  function renderBanksTable(banks) {
    $("bankCountBadge").textContent = banks.length;
    if (!banks.length) {
      $("banksTableWrap").innerHTML = `<div class="empty-state">No banks matched your view.</div>`;
      return;
    }
    const rows = banks
      .map((b) => {
        const addr = b.address;
        const addrText = addr ? `${escapeHtml(addr.street)}, ${escapeHtml(addr.city)}, ${escapeHtml(addr.state)} - ${escapeHtml(addr.pincode)}` : "—";
        const addrJson = addr ? escapeHtml(JSON.stringify(addr)) : "";
        return `
          <tr>
            <td class="mono">${escapeHtml(b.bankId)}</td>
            <td><strong>${escapeHtml(b.bankName)}</strong><br><span class="hint">${escapeHtml(b.branchName)}</span></td>
            <td class="mono">${escapeHtml(b.ifsc)}</td>
            <td class="mono">${escapeHtml(b.contact)}</td>
            <td>${addrText}</td>
            <td>
              <div class="actions-cell">
                ${addr ? `<button class="btn btn-secondary btn-sm" data-edit-addr='${addrJson}'>Edit Addr</button>` : ""}
                <button class="btn btn-danger-outline btn-sm" data-delete-bank="${escapeHtml(b.bankId)}" data-bank-name="${escapeHtml(b.bankName)}">Delete</button>
              </div>
            </td>
          </tr>`;
      })
      .join("");

    $("banksTableWrap").innerHTML = `
      <table>
        <thead>
          <tr><th>ID</th><th>Bank / Branch</th><th>IFSC</th><th>Contact</th><th>Address</th><th>Actions</th></tr>
        </thead>
        <tbody>${rows}</tbody>
      </table>`;
  }

  function renderAccountsTable(accounts) {
    $("accountCountBadge").textContent = accounts.length;
    if (!accounts.length) {
      $("accountsTableWrap").innerHTML = `<div class="empty-state">No accounts matched your view.</div>`;
      return;
    }
    const rows = accounts
      .map(
        (a) => `
        <tr>
          <td class="mono">${escapeHtml(a.accountID)}</td>
          <td class="mono">${escapeHtml(a.accountNumber)}</td>
          <td><strong>${escapeHtml(a.accountHolderName)}</strong></td>
          <td><span class="type-pill ${escapeHtml(a.accountType)}">${escapeHtml(a.accountType)}</span></td>
          <td class="num">${formatINR(a.balance)}</td>
          <td>${a.bank ? `${escapeHtml(a.bank.bankName)}<br><span class="hint mono">${escapeHtml(a.bank.ifsc)}</span>` : "—"}</td>
          <td>
            <div class="actions-cell">
              <button class="btn btn-success btn-sm" data-quick-tx="deposit" data-acc-id="${escapeHtml(a.accountID)}">Deposit</button>
              <button class="btn btn-warning btn-sm" data-quick-tx="withdraw" data-acc-id="${escapeHtml(a.accountID)}">Withdraw</button>
              <button class="btn btn-secondary btn-sm" data-quick-tx="transfer" data-acc-id="${escapeHtml(a.accountID)}">Transfer</button>
              <button class="btn btn-danger-outline btn-sm" data-delete-acc="${escapeHtml(a.accountID)}" data-acc-num="${escapeHtml(a.accountNumber)}">Delete</button>
            </div>
          </td>
        </tr>`
      )
      .join("");

    $("accountsTableWrap").innerHTML = `
      <table>
        <thead>
          <tr><th>ID</th><th>Account #</th><th>Holder</th><th>Type</th><th>Balance</th><th>Bank</th><th>Actions</th></tr>
        </thead>
        <tbody>${rows}</tbody>
      </table>`;
  }

  function renderAddressesTable(addresses) {
    $("addressCountBadge").textContent = addresses.length;
    if (!addresses.length) {
      $("addressesTableWrap").innerHTML = `<div class="empty-state">No addresses found.</div>`;
      return;
    }
    const rows = addresses
      .map((addr) => {
        const addrObj = {
          addressId: addr.addressId,
          street: addr.street,
          city: addr.city,
          state: addr.state,
          pincode: addr.pincode,
        };
        const bankLabel = addr.bankName ? `${escapeHtml(addr.bankName)} (#${escapeHtml(addr.bankId)})` : "Linked bank";
        return `
          <tr>
            <td class="mono">${escapeHtml(addr.addressId)}</td>
            <td>${escapeHtml(addr.street)}</td>
            <td>${escapeHtml(addr.city)}</td>
            <td>${escapeHtml(addr.state)}</td>
            <td class="mono">${escapeHtml(addr.pincode)}</td>
            <td><span class="hint">${bankLabel}</span></td>
            <td>
              <button class="btn btn-secondary btn-sm" data-edit-addr='${escapeHtml(JSON.stringify(addrObj))}'>Edit</button>
            </td>
          </tr>`;
      })
      .join("");

    $("addressesTableWrap").innerHTML = `
      <table>
        <thead>
          <tr><th>Address ID</th><th>Street</th><th>City</th><th>State</th><th>Pincode</th><th>Bank</th><th>Actions</th></tr>
        </thead>
        <tbody>${rows}</tbody>
      </table>`;
  }

  function renderActivity() {
    const wrap = $("activityLogWrap");
    if (!state.activity.length) {
      wrap.innerHTML = `<div class="empty-state">Perform a deposit, withdrawal, transfer, or record change to see live activity here.</div>`;
      return;
    }
    wrap.innerHTML = state.activity
      .map(
        (item) => `
        <div class="activity-item">
          <div class="activity-left">
            <span class="tx-tag ${item.ok ? escapeHtml(item.kind) : "error"}">${escapeHtml(item.ok ? item.kind : "error")}</span>
            <span class="activity-msg">${escapeHtml(item.message)}</span>
          </div>
          <span class="activity-time">${escapeHtml(item.time)}</span>
        </div>`
      )
      .join("");
  }

  function populateBankSelects() {
    const bankSel = $("createAccBankId");
    if (!state.banks.length) {
      bankSel.innerHTML = `<option value="">No banks available — register a bank first</option>`;
    } else {
      bankSel.innerHTML = state.banks
        .map((b) => `<option value="${escapeHtml(b.bankId)}">${escapeHtml(b.bankName)} — ${escapeHtml(b.branchName)} (${escapeHtml(b.ifsc)})</option>`)
        .join("");
    }
    if ($("accountSearchMode").value === "bank") {
      syncAccountFilterInputs();
    }
  }

  function populateAccountSelects() {
    const options = state.accounts.length
      ? state.accounts
          .map(
            (a) =>
              `<option value="${escapeHtml(a.accountID)}">#${escapeHtml(a.accountNumber)} — ${escapeHtml(a.accountHolderName)} (${escapeHtml(a.accountType)}, ${formatINR(a.balance)})</option>`
          )
          .join("")
      : `<option value="">No accounts available</option>`;

    ["depositAccountId", "withdrawAccountId", "transferSenderId", "transferReceiverId"].forEach((id) => {
      const sel = $(id);
      const prev = sel.value;
      sel.innerHTML = options;
      if (prev && state.accounts.some((a) => String(a.accountID) === String(prev))) {
        sel.value = prev;
      }
    });

    const recv = $("transferReceiverId");
    if (state.accounts.length >= 2 && recv.value === $("transferSenderId").value) {
      recv.selectedIndex = 1;
    }
    updateTransactionHints();
  }

  function syncAccountFilterInputs() {
    const mode = $("accountSearchMode").value;
    const textInput = $("accountSearchValue");
    const selectInput = $("accountSearchSelect");

    if (mode === "all") {
      textInput.hidden = false;
      textInput.disabled = true;
      textInput.value = "";
      textInput.placeholder = "Showing all accounts";
      selectInput.hidden = true;
    } else if (mode === "type") {
      textInput.hidden = true;
      selectInput.hidden = false;
      selectInput.innerHTML = `
        <option value="savings">savings</option>
        <option value="current">current</option>
        <option value="zeroBalance">zeroBalance</option>`;
    } else if (mode === "bank") {
      textInput.hidden = true;
      selectInput.hidden = false;
      selectInput.innerHTML = state.banks.length
        ? state.banks.map((b) => `<option value="${escapeHtml(b.bankId)}">${escapeHtml(b.bankName)} (#${escapeHtml(b.bankId)})</option>`).join("")
        : `<option value="">No banks available</option>`;
    } else {
      textInput.hidden = false;
      textInput.disabled = false;
      selectInput.hidden = true;
      const placeholders = {
        id: "Enter Account ID (e.g. 1)",
        accountNum: "Enter Account Number (e.g. 100001)",
        balance: "Enter minimum balance (e.g. 2000)",
      };
      textInput.placeholder = placeholders[mode] || "Enter search value...";
    }
  }

  function openEditAddressModal(addr) {
    $("editAddressId").value = addr.addressId;
    $("editStreet").value = addr.street || "";
    $("editCity").value = addr.city || "";
    $("editState").value = addr.state || "";
    $("editPincode").value = addr.pincode || "";
    $("addressModalTitle").textContent = `Update Address #${addr.addressId}`;
    openModal("addressModal");
  }

  // ---------- Event Wiring ----------
  document.addEventListener("DOMContentLoaded", () => {
    // Nav
    document.querySelectorAll(".nav-item").forEach((btn) => {
      btn.addEventListener("click", () => switchTab(btn.dataset.tab));
    });
    document.querySelectorAll("[data-goto]").forEach((btn) => {
      btn.addEventListener("click", () => switchTab(btn.dataset.goto));
    });
    $("mobileMenuBtn").addEventListener("click", () => {
      $("sidebar").classList.toggle("open");
    });

    // Quick actions
    document.querySelectorAll("[data-qa]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const qa = btn.dataset.qa;
        if (qa === "new-bank") openModal("bankModal");
        if (qa === "new-account") {
          populateBankSelects();
          openModal("accountModal");
        }
        if (qa === "transactions") switchTab("transactions");
        if (qa === "addresses") switchTab("addresses");
      });
    });

    // Header & modal triggers
    $("refreshAllBtn").addEventListener("click", () => loadAllData(true));
    $("openNewBankBtn").addEventListener("click", () => openModal("bankModal"));
    $("banksTabNewBtn").addEventListener("click", () => openModal("bankModal"));
    $("openNewAccountBtn").addEventListener("click", () => {
      populateBankSelects();
      openModal("accountModal");
    });
    $("accountsTabNewBtn").addEventListener("click", () => {
      populateBankSelects();
      openModal("accountModal");
    });

    document.querySelectorAll("[data-close]").forEach((btn) => {
      btn.addEventListener("click", () => {
        if (btn.dataset.close === "confirmModal") {
          settleConfirm(false);
        } else {
          closeModal(btn.dataset.close);
        }
      });
    });
    document.querySelectorAll(".modal-backdrop").forEach((bd) => {
      bd.addEventListener("click", (e) => {
        if (e.target === bd) {
          if (bd.id === "confirmModal") {
            settleConfirm(false);
          } else {
            bd.hidden = true;
          }
        }
      });
    });
    $("confirmModalOkBtn").addEventListener("click", () => settleConfirm(true));
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape") {
        if (!$("confirmModal").hidden) {
          settleConfirm(false);
        } else {
          document.querySelectorAll(".modal-backdrop").forEach((bd) => {
            bd.hidden = true;
          });
        }
      }
    });
    ["depositAccountId", "withdrawAccountId", "transferSenderId", "transferReceiverId"].forEach((id) => {
      $(id).addEventListener("change", updateTransactionHints);
    });

    // Account type balance hint
    $("createAccType").addEventListener("change", () => {
      const t = $("createAccType").value;
      $("createAccBalanceHint").textContent =
        t === "zeroBalance"
          ? "Zero-balance accounts can start at ₹0."
          : `Minimum ₹1,500 required for ${t} accounts.`;
    });

    // CREATE BANK
    $("createBankForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const fd = new FormData(e.target);
        const body = {
          bankName: fd.get("bankName").trim(),
          ifsc: fd.get("ifsc").trim().toUpperCase(),
          branchName: fd.get("branchName").trim(),
          contact: Number(fd.get("contact")),
          address: {
            street: fd.get("street").trim(),
            city: fd.get("city").trim(),
            state: fd.get("state").trim(),
            pincode: Number(fd.get("pincode")),
          },
        };
        try {
          const res = await api("/bank", { method: "POST", body });
          toast(res.message, "success", `Bank Created (${res.statusCode})`);
          addActivity("bank", `Registered bank ${res.data.bankName} (${res.data.ifsc})`);
          e.target.reset();
          closeModal("bankModal");
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Error (${err.status || "NET"})`);
          addActivity("bank", err.message, false);
        }
      });
    });

    // CREATE ACCOUNT
    $("createAccountForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const fd = new FormData(e.target);
        const bankId = Number(fd.get("bankId"));
        if (!bankId) {
          toast("Please register a bank first before opening an account.", "error", "Bank Required");
          return;
        }
        const body = {
          accountNumber: Number(fd.get("accountNumber")),
          accountHolderName: fd.get("accountHolderName").trim(),
          accountType: fd.get("accountType"),
          balance: Number(fd.get("balance")),
          bank: { bankId },
        };
        try {
          const res = await api("/acc", { method: "POST", body });
          toast(res.message, "success", `Account Created (${res.statusCode})`);
          addActivity("account", `Opened ${res.data.accountType} account #${res.data.accountNumber} for ${res.data.accountHolderName}`);
          e.target.reset();
          $("createAccBalanceHint").textContent = "Minimum ₹1,500 required for savings accounts.";
          closeModal("accountModal");
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Error (${err.status || "NET"})`);
          addActivity("account", err.message, false);
        }
      });
    });

    // EDIT ADDRESS
    $("editAddressForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const id = $("editAddressId").value;
        const body = {
          street: $("editStreet").value.trim(),
          city: $("editCity").value.trim(),
          state: $("editState").value.trim(),
          pincode: Number($("editPincode").value),
        };
        try {
          const res = await api(`/address/${encodeURIComponent(id)}`, { method: "PATCH", body });
          toast(res.message, "success", `Address Updated (${res.statusCode})`);
          addActivity("address", `Updated address #${id} (${res.data.city}, ${res.data.pincode})`);
          closeModal("addressModal");
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Error (${err.status || "NET"})`);
          addActivity("address", err.message, false);
        }
      });
    });

    // BANK SEARCH
    $("bankSearchMode").addEventListener("change", () => {
      const mode = $("bankSearchMode").value;
      const inp = $("bankSearchValue");
      inp.disabled = mode === "all";
      inp.value = "";
      const placeholders = {
        all: "Showing all banks",
        id: "Enter Bank ID (e.g. 1)",
        ifsc: "Enter IFSC (e.g. SBIN0001234)",
        city: "Enter City (e.g. Bengaluru)",
        contact: "Enter 10-digit contact",
        addressId: "Enter Address ID (e.g. 1)",
      };
      inp.placeholder = placeholders[mode] || "Enter search value...";
    });

    $("bankSearchForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      const mode = $("bankSearchMode").value;
      const val = $("bankSearchValue").value.trim();
      state.bankPageMode = false;
      $("bankPager").hidden = true;

      if (mode === "all") {
        await loadAllData(true);
        return;
      }
      if (!val) {
        toast("Please enter a search value.", "error", "Validation");
        return;
      }

      const routeMap = {
        id: `/bank/${encodeURIComponent(val)}`,
        ifsc: `/bank/ifsc/${encodeURIComponent(val)}`,
        city: `/bank/city/${encodeURIComponent(val)}`,
        contact: `/bank/contact/${encodeURIComponent(val)}`,
        addressId: `/bank/address/${encodeURIComponent(val)}`,
      };
      try {
        const res = await api(routeMap[mode]);
        const list = Array.isArray(res.data) ? res.data : res.data ? [res.data] : [];
        renderBanksTable(list);
        toast(res.message, "success", `Found ${list.length}`);
      } catch (err) {
        renderBanksTable([]);
        toast(err.message, "error", `Error (${err.status || "NET"})`);
      }
    });

    $("bankResetBtn").addEventListener("click", () => {
      $("bankSearchMode").value = "all";
      $("bankSearchValue").value = "";
      $("bankSearchValue").disabled = true;
      loadAllData(true);
    });

    // BANK PAGINATION
    async function loadBankPage(pageNo) {
      const field = $("bankSortField").value;
      const size = Number($("bankPageSize").value);
      try {
        const res = await api(`/bank/page/sorted/${encodeURIComponent(field)}/${pageNo}/${size}`);
        const pageData = res.data;
        state.bankPageMode = true;
        state.bankPage = pageData.number;
        state.bankTotalPages = pageData.totalPages;
        renderBanksTable(pageData.content || []);
        $("bankPager").hidden = false;
        $("bankPageInfo").textContent = `Page ${pageData.number + 1} of ${Math.max(pageData.totalPages, 1)}`;
        $("bankPrevPageBtn").disabled = pageData.first;
        $("bankNextPageBtn").disabled = pageData.last;
        toast(res.message, "success", "Paginated Results");
      } catch (err) {
        toast(err.message, "error", `Error (${err.status || "NET"})`);
      }
    }

    $("bankApplyPageBtn").addEventListener("click", () => loadBankPage(0));
    $("bankPrevPageBtn").addEventListener("click", () => {
      if (state.bankPage > 0) loadBankPage(state.bankPage - 1);
    });
    $("bankNextPageBtn").addEventListener("click", () => {
      if (state.bankPage + 1 < state.bankTotalPages) loadBankPage(state.bankPage + 1);
    });

    // ACCOUNT SEARCH / FILTER / SORT
    $("accountSearchMode").addEventListener("change", syncAccountFilterInputs);

    $("accountSearchForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      const mode = $("accountSearchMode").value;
      if (mode === "all") {
        await loadAllData(true);
        return;
      }
      const val = (mode === "type" || mode === "bank" ? $("accountSearchSelect").value : $("accountSearchValue").value).trim();
      if (!val) {
        toast("Please provide a filter value.", "error", "Validation");
        return;
      }
      const routeMap = {
        id: `/acc/${encodeURIComponent(val)}`,
        accountNum: `/acc/accountNum/${encodeURIComponent(val)}`,
        bank: `/acc/bank/${encodeURIComponent(val)}`,
        type: `/acc/type/${encodeURIComponent(val)}`,
        balance: `/acc/balance/${encodeURIComponent(val)}`,
      };
      try {
        const res = await api(routeMap[mode]);
        const list = Array.isArray(res.data) ? res.data : res.data ? [res.data] : [];
        renderAccountsTable(list);
        toast(res.message, "success", `Found ${list.length}`);
      } catch (err) {
        renderAccountsTable([]);
        toast(err.message, "error", `Error (${err.status || "NET"})`);
      }
    });

    $("accountResetBtn").addEventListener("click", () => {
      $("accountSearchMode").value = "all";
      $("accountSortField").value = "";
      syncAccountFilterInputs();
      loadAllData(true);
    });

    $("accountSortBtn").addEventListener("click", async () => {
      const field = $("accountSortField").value;
      if (!field) {
        await loadAllData(true);
        return;
      }
      try {
        const res = await api(`/acc/sort/${encodeURIComponent(field)}`);
        renderAccountsTable(Array.isArray(res.data) ? res.data : []);
        toast(res.message, "success", "Sorted");
      } catch (err) {
        toast(err.message, "error", `Error (${err.status || "NET"})`);
      }
    });

    // ADDRESS SEARCH
    $("addressSearchMode").addEventListener("change", () => {
      const mode = $("addressSearchMode").value;
      const v1 = $("addressSearchValue1");
      const v2 = $("addressSearchValue2");
      v1.value = "";
      v2.value = "";
      v1.disabled = mode === "all";
      v2.hidden = mode !== "cityStreet";
      const placeholders = {
        all: "Showing all branch addresses",
        id: "Enter Address ID (e.g. 1)",
        bank: "Enter Bank ID (e.g. 1)",
        city: "Enter City (e.g. Bengaluru)",
        cityStreet: "Enter City (e.g. Bengaluru)",
      };
      v1.placeholder = placeholders[mode] || "Enter value...";
    });

    $("addressSearchForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      const mode = $("addressSearchMode").value;
      const v1 = $("addressSearchValue1").value.trim();
      const v2 = $("addressSearchValue2").value.trim();
      if (mode === "all") {
        renderAddressesTable(extractBankAddresses(state.banks));
        return;
      }
      if (!v1 || (mode === "cityStreet" && !v2)) {
        toast("Please enter the required search field(s).", "error", "Validation");
        return;
      }
      const routeMap = {
        id: `/address/${encodeURIComponent(v1)}`,
        bank: `/address/bank/${encodeURIComponent(v1)}`,
        city: `/address/city/${encodeURIComponent(v1)}`,
        cityStreet: `/address/city/${encodeURIComponent(v1)}/${encodeURIComponent(v2)}`,
      };
      try {
        const res = await api(routeMap[mode]);
        const list = Array.isArray(res.data) ? res.data : res.data ? [res.data] : [];
        renderAddressesTable(list);
        toast(res.message, "success", `Found ${list.length}`);
      } catch (err) {
        renderAddressesTable([]);
        toast(err.message, "error", `Error (${err.status || "NET"})`);
      }
    });

    $("addressResetBtn").addEventListener("click", () => {
      $("addressSearchMode").value = "all";
      $("addressSearchValue1").value = "";
      $("addressSearchValue1").disabled = true;
      $("addressSearchValue2").value = "";
      $("addressSearchValue2").hidden = true;
      renderAddressesTable(extractBankAddresses(state.banks));
    });

    // TRANSACTIONS
    $("depositForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const id = $("depositAccountId").value;
        const amount = $("depositAmount").value;
        if (!id) return toast("No account selected.", "error", "Validation");
        try {
          const res = await api(`/acc/id/${encodeURIComponent(id)}/deposit/${encodeURIComponent(amount)}`, { method: "PATCH" });
          toast(`${res.message} · New balance: ${formatINR(res.data.balance)}`, "success", "Deposit Complete");
          addActivity("deposit", `${res.message} (Balance: ${formatINR(res.data.balance)})`);
          e.target.reset();
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Deposit Failed (${err.status || "NET"})`);
          addActivity("deposit", err.message, false);
        }
      });
    });

    $("withdrawForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const id = $("withdrawAccountId").value;
        const amount = $("withdrawAmount").value;
        if (!id) return toast("No account selected.", "error", "Validation");
        try {
          const res = await api(`/acc/id/${encodeURIComponent(id)}/withdraw/${encodeURIComponent(amount)}`, { method: "PATCH" });
          toast(`${res.message} · New balance: ${formatINR(res.data.balance)}`, "success", "Withdrawal Complete");
          addActivity("withdraw", `${res.message} (Balance: ${formatINR(res.data.balance)})`);
          e.target.reset();
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Withdrawal Failed (${err.status || "NET"})`);
          addActivity("withdraw", err.message, false);
        }
      });
    });

    $("transferForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      await withBusy(e.target, async () => {
        const senderId = $("transferSenderId").value;
        const receiverId = $("transferReceiverId").value;
        const amount = $("transferAmount").value;
        if (!senderId || !receiverId) return toast("Select both sender and receiver accounts.", "error", "Validation");
        if (senderId === receiverId) return toast("Sender and receiver accounts must be different.", "error", "Validation");
        try {
          const res = await api(
            `/acc/id/${encodeURIComponent(senderId)}/transfer/id/${encodeURIComponent(receiverId)}/${encodeURIComponent(amount)}`,
            { method: "PATCH" }
          );
          toast(`${res.message} · Receiver balance: ${formatINR(res.data.balance)}`, "success", "Transfer Complete");
          addActivity("transfer", res.message);
          e.target.reset();
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Transfer Failed (${err.status || "NET"})`);
          addActivity("transfer", err.message, false);
        }
      });
    });

    $("clearActivityBtn").addEventListener("click", () => {
      state.activity = [];
      renderActivity();
    });

    // Delegated table actions
    document.body.addEventListener("click", async (e) => {
      const editBtn = e.target.closest("[data-edit-addr]");
      if (editBtn) {
        const addr = JSON.parse(editBtn.dataset.editAddr);
        openEditAddressModal(addr);
        return;
      }

      const delBankBtn = e.target.closest("[data-delete-bank]");
      if (delBankBtn) {
        const id = delBankBtn.dataset.deleteBank;
        const name = delBankBtn.dataset.bankName;
        const ok = await confirmDialog({
          title: "Delete Bank",
          message: `Permanently delete bank "${name}" (ID ${id})? Banks with active accounts cannot be deleted.`,
          okText: "Delete Bank",
        });
        if (!ok) return;
        try {
          const res = await api(`/bank/${encodeURIComponent(id)}`, { method: "DELETE" });
          toast(res.message, "success", "Bank Deleted");
          addActivity("delete", `Deleted bank "${name}" (ID ${id})`);
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Delete Failed (${err.status || "NET"})`);
          addActivity("delete", err.message, false);
        }
        return;
      }

      const delAccBtn = e.target.closest("[data-delete-acc]");
      if (delAccBtn) {
        const id = delAccBtn.dataset.deleteAcc;
        const num = delAccBtn.dataset.accNum;
        const ok = await confirmDialog({
          title: "Delete Account",
          message: `Permanently delete account #${num} (ID ${id})? This action cannot be undone.`,
          okText: "Delete Account",
        });
        if (!ok) return;
        try {
          const res = await api(`/acc/${encodeURIComponent(id)}`, { method: "DELETE" });
          toast(res.message, "success", "Account Deleted");
          addActivity("delete", `Deleted account #${num} (ID ${id})`);
          await loadAllData(false);
        } catch (err) {
          toast(err.message, "error", `Delete Failed (${err.status || "NET"})`);
          addActivity("delete", err.message, false);
        }
        return;
      }

      const quickTxBtn = e.target.closest("[data-quick-tx]");
      if (quickTxBtn) {
        const kind = quickTxBtn.dataset.quickTx;
        const accId = quickTxBtn.dataset.accId;
        switchTab("transactions");
        if (kind === "deposit") {
          $("depositAccountId").value = accId;
          updateTransactionHints();
          $("depositAmount").focus();
        } else if (kind === "withdraw") {
          $("withdrawAccountId").value = accId;
          updateTransactionHints();
          $("withdrawAmount").focus();
        } else if (kind === "transfer") {
          $("transferSenderId").value = accId;
          const other = state.accounts.find((a) => String(a.accountID) !== String(accId));
          if (other) $("transferReceiverId").value = other.accountID;
          updateTransactionHints();
          $("transferAmount").focus();
        }
      }
    });

    // Initial load
    loadAllData(true);
  });
})();
