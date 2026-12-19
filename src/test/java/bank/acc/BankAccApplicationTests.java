package bank.acc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import bank.acc.entity.Account;
import bank.acc.entity.AccountType;
import bank.acc.entity.Address;
import bank.acc.entity.Bank;
import bank.acc.exception.DuplicateException;
import bank.acc.exception.InsufficientBalanceException;
import bank.acc.exception.InvalidInputException;
import bank.acc.exception.InvalidPincodeException;
import bank.acc.exception.MinimumBalanceException;
import bank.acc.service.AccountService;
import bank.acc.service.AddressService;
import bank.acc.service.BankService;

@SpringBootTest
@Transactional
class BankAccApplicationTests {

	@Autowired
	private BankService bankService;

	@Autowired
	private AccountService accountService;

	@Autowired
	private AddressService addressService;

	private Bank createSampleBank(String ifsc, long contact, int pincode) {
		Address address = new Address();
		address.setStreet("MG Road");
		address.setCity("Bengaluru");
		address.setState("KA");
		address.setPincode(pincode);

		Bank bank = new Bank();
		bank.setBankName("Test Bank");
		bank.setIfsc(ifsc);
		bank.setBranchName("Main");
		bank.setContact(contact);
		bank.setAddress(address);
		return bankService.saveBankRecord(bank).getData();
	}

	private Account createSampleAccount(Bank bank, long accNum, AccountType type, double balance) {
		Account acc = new Account();
		acc.setAccountNumber(accNum);
		acc.setAccountHolderName("Holder " + accNum);
		acc.setAccountType(type);
		acc.setBalance(balance);
		acc.setBank(bank);
		return accountService.saveAccount(acc).getData();
	}

	@Test
	void contextLoads() {
		assertTrue(accountService.getAllAccountRecords().getData().isEmpty());
		assertTrue(bankService.getAllBankRecords().getData().isEmpty());
	}

	@Test
	void bankNullAddressAndDeleteGuard() {
		Bank bankNoAddress = new Bank();
		bankNoAddress.setBankName("No Addr");
		bankNoAddress.setIfsc("NOAD0001111");
		bankNoAddress.setContact(9876543211L);
		assertThrows(InvalidPincodeException.class, () -> bankService.saveBankRecord(bankNoAddress));

		Bank bank = createSampleBank("SBIN0009991", 9876543212L, 560011);
		Account acc = createSampleAccount(bank, 900001L, AccountType.savings, 5000.0);

		assertThrows(InvalidInputException.class, () -> bankService.deleteBankRecordById(bank.getBankId()));

		accountService.deleteAccountRecordById(acc.getAccountID());
		assertEquals(bank.getBankId(), bankService.deleteBankRecordById(bank.getBankId()).getData().getBankId());
	}

	@Test
	void bankContactMessageHasNoTypoAndIfscHasSpace() {
		createSampleBank("SBIN0009992", 9876543213L, 560012);
		String msg = bankService.getBankRecordByContact(9876543213L).getMessage();
		assertEquals("Bank details retrieved successfully for contact 9876543213", msg);

		Exception ex = assertThrows(RuntimeException.class, () -> bankService.getBankRecordByIfsc("MISS000"));
		assertEquals("Bank not found with ifsc MISS000", ex.getMessage());
	}

	@Test
	void addressUpdateValidatesPincodeTypeLengthAndDuplicates() {
		Bank b1 = createSampleBank("HDFC0009991", 9876543214L, 560013);
		createSampleBank("HDFC0009992", 9876543215L, 560014);
		Integer addrId = b1.getAddress().getAddressId();

		assertThrows(InvalidPincodeException.class,
				() -> addressService.updateAddressById(addrId, Map.of("pincode", "notanint")));
		assertThrows(InvalidPincodeException.class,
				() -> addressService.updateAddressById(addrId, Map.of("pincode", 12)));
		assertThrows(DuplicateException.class,
				() -> addressService.updateAddressById(addrId, Map.of("pincode", 560014)));

		Address updated = addressService.updateAddressById(addrId, Map.of("pincode", 560015)).getData();
		assertEquals(560015, updated.getPincode());
	}

	@Test
	void accountRulesZeroBalanceDuplicateAndTransfers() {
		Bank bank = createSampleBank("ICIC0009991", 9876543216L, 560016);

		Account savings = createSampleAccount(bank, 900010L, AccountType.savings, 5000.0);
		Account zero = createSampleAccount(bank, 900011L, AccountType.zeroBalance, 0.0);

		assertThrows(MinimumBalanceException.class,
				() -> createSampleAccount(bank, 900012L, AccountType.savings, 500.0));
		assertThrows(DuplicateException.class,
				() -> createSampleAccount(bank, 900010L, AccountType.savings, 5000.0));
		assertThrows(InvalidInputException.class, () -> {
			Account noBank = new Account();
			noBank.setAccountNumber(900013L);
			noBank.setAccountType(AccountType.savings);
			noBank.setBalance(2000.0);
			accountService.saveAccount(noBank);
		});

		accountService.depositAmountInAcc(zero.getAccountID(), 500.0);
		accountService.withdrawAmountInAcc(zero.getAccountID(), 500.0);
		assertEquals(0.0, accountService.getAccountRecordById(zero.getAccountID()).getData().getBalance());

		assertThrows(InvalidInputException.class,
				() -> accountService.transferAmountTo(savings.getAccountID(), savings.getAccountID(), 100.0));
		assertThrows(InsufficientBalanceException.class,
				() -> accountService.transferAmountTo(savings.getAccountID(), zero.getAccountID(), 4000.0));

		accountService.transferAmountTo(savings.getAccountID(), zero.getAccountID(), 1000.0);
		assertEquals(4000.0, accountService.getAccountRecordById(savings.getAccountID()).getData().getBalance());
		assertEquals(1000.0, accountService.getAccountRecordById(zero.getAccountID()).getData().getBalance());
	}

}
