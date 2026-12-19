package bank.acc.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Account;
import bank.acc.entity.AccountType;
import bank.acc.entity.Bank;
import bank.acc.exception.BankNotFoundException;
import bank.acc.exception.DuplicateException;
import bank.acc.exception.InsufficientBalanceException;
import bank.acc.exception.InvalidAmountException;
import bank.acc.exception.InvalidInputException;
import bank.acc.exception.MinimumBalanceException;
import bank.acc.exception.NoAccountFoundException;
import bank.acc.repository.AccountRepository;
import bank.acc.repository.BankRepository;

@Service
public class AccountService {

	private static final double MINIMUM_BALANCE = 1500.0;

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private BankRepository bankRepository;

	private double getMinimumBalanceFor(AccountType type) {
		return type == AccountType.zeroBalance ? 0.0 : MINIMUM_BALANCE;
	}

	public ResponseStructure<Account> saveAccount(Account acc) {
		if (acc == null || acc.getBank() == null || acc.getBank().getBankId() == null) {
			throw new InvalidInputException("Bank details with a valid bankId are required");
		}
		if (acc.getAccountNumber() == null) {
			throw new InvalidInputException("Account number is required");
		}
		if (acc.getAccountType() == null) {
			throw new InvalidInputException("Account type is required");
		}
		if (acc.getBalance() == null) {
			throw new InvalidInputException("Initial balance is required");
		}

		Optional<Bank> opt = bankRepository.findById(acc.getBank().getBankId());
		if (opt.isEmpty())
			throw new BankNotFoundException("Bank not found with id " + acc.getBank().getBankId());

		if (accountRepository.existsByAccountNumber(acc.getAccountNumber()))
			throw new DuplicateException("Duplicate account number!! Account number already exists in DB");

		if (acc.getBalance() < 0)
			throw new InvalidAmountException("Balance cannot be negative");

		double minBalance = getMinimumBalanceFor(acc.getAccountType());
		if (acc.getBalance() < minBalance)
			throw new MinimumBalanceException("Balance cannot be less than " + (int) minBalance);

		acc.setBank(opt.get());
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		res.setStatusCode(HttpStatus.CREATED.value());
		res.setMessage("Account record saved successfully");
		res.setData(accountRepository.save(acc));
		return res;
	}

	public ResponseStructure<List<Account>> getAllAccountRecords() {
		ResponseStructure<List<Account>> res = new ResponseStructure<List<Account>>();
		List<Account> accounts = accountRepository.findAll();
		res.setStatusCode(HttpStatus.OK.value());
		res.setMessage("All accounts retrieved successfully");
		res.setData(accounts);
		return res;
	}

	public ResponseStructure<Account> getAccountRecordById(Integer id) {
		Optional<Account> opt = accountRepository.findById(id);
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		if (opt.isEmpty())
			throw new NoAccountFoundException("No accounts found with id " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Accounts retrieved successfully");
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<Account> deleteAccountRecordById(Integer id) {
		Optional<Account> opt = accountRepository.findById(id);
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		if (opt.isEmpty())
			throw new NoAccountFoundException("No accounts found with id " + id);
		else {
			accountRepository.delete(opt.get());
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Account deleted successfully");
			res.setData(opt.get());
			return res;
		}
	}

	@Transactional
	public ResponseStructure<Account> depositAmountInAcc(Integer id, Double amount) {

		if (amount == null || amount <= 0.0)
			throw new InvalidAmountException("Amount cannot be negative or zero");

		Optional<Account> opt = accountRepository.findById(id);
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		if (opt.isEmpty())
			throw new NoAccountFoundException("No account found with id " + id);
		else {

			Account acc = opt.get();
			acc.setBalance(acc.getBalance() + amount);
			Account saved = accountRepository.save(acc);
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Amount " + amount + " successfully deposited in account with id " + id);
			res.setData(saved);
			return res;
		}
	}

	@Transactional
	public ResponseStructure<Account> withdrawAmountInAcc(Integer id, Double amount) {

		if (amount == null || amount <= 0.0)
			throw new InvalidAmountException("Amount cannot be negative or zero");

		Optional<Account> opt = accountRepository.findById(id);
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		if (opt.isEmpty())
			throw new NoAccountFoundException("No account found with id " + id);
		else {
			Account acc = opt.get();
			double minBalance = getMinimumBalanceFor(acc.getAccountType());

			if (acc.getBalance() == 0.0 || (acc.getBalance() - amount) < minBalance)
				throw new InsufficientBalanceException("Insufficient balance");
			else {
				acc.setBalance(acc.getBalance() - amount);
				Account saved = accountRepository.save(acc);
				res.setStatusCode(HttpStatus.OK.value());
				res.setMessage("Amount " + amount + " successfully withdrawn from account with id " + id);
				res.setData(saved);
				return res;
			}
		}
	}

	@Transactional
	public ResponseStructure<Account> transferAmountTo(Integer senderId, Integer receiverId, Double amount) {

		if (amount == null || amount <= 0.0)
			throw new InvalidAmountException("Amount cannot be negative or zero");

		if (senderId.equals(receiverId))
			throw new InvalidInputException("Cannot transfer to the same account");

		Optional<Account> senderAcc = accountRepository.findById(senderId);

		ResponseStructure<Account> res = new ResponseStructure<Account>();

		Optional<Account> receiverAcc = accountRepository.findById(receiverId);

		if (senderAcc.isEmpty())
			throw new NoAccountFoundException("Sender account not found");
		else if (receiverAcc.isEmpty())
			throw new NoAccountFoundException("Receiver account not found");
		else {
			Account sender = senderAcc.get();
			double minBalance = getMinimumBalanceFor(sender.getAccountType());

			if (sender.getBalance() == 0.0 || (sender.getBalance() - amount) < minBalance)
				throw new InsufficientBalanceException("Insufficient balance");

			sender.setBalance(sender.getBalance() - amount);

			Account receiver = receiverAcc.get();
			receiver.setBalance(receiver.getBalance() + amount);

			accountRepository.save(sender);
			Account savedReceiver = accountRepository.save(receiver);

			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Amount " + amount + " transferred from account id " + senderId + " to account id "
					+ receiverId + " successfully");
			res.setData(savedReceiver);
			return res;
		}
	}

	public ResponseStructure<List<Account>> getAccountRecordsByBank(Integer id) {
		List<Account> accounts = accountRepository.getAccountByBank(id);
		ResponseStructure<List<Account>> res = new ResponseStructure<List<Account>>();
		if (accounts.isEmpty())
			throw new NoAccountFoundException("No accounts found of bank id " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("All the accounts in bank of id " + id);
			res.setData(accounts);
			return res;
		}
	}

	public ResponseStructure<List<Account>> getAccountByAccountType(AccountType type) {
		List<Account> accounts = accountRepository.findByAccountType(type);
		ResponseStructure<List<Account>> res = new ResponseStructure<List<Account>>();
		if (accounts.isEmpty())
			throw new NoAccountFoundException("No accounts found for account type " + type);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("All accounts with account type as " + type);
			res.setData(accounts);
			return res;
		}
	}

	public ResponseStructure<List<Account>> getAccountByBalanceGreaterThan(Double balance) {
		List<Account> accounts = accountRepository.findByBalanceGreaterThan(balance);
		ResponseStructure<List<Account>> res = new ResponseStructure<List<Account>>();
		if (accounts.isEmpty())
			throw new NoAccountFoundException("No accounts found with balance greater than " + balance);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("All the accounts retrieved with balance greater than " + balance);
			res.setData(accounts);
			return res;
		}
	}

	public ResponseStructure<Account> getAccountByAccountNumber(Long number) {
		Optional<Account> opt = accountRepository.findByAccountNumber(number);
		ResponseStructure<Account> res = new ResponseStructure<Account>();
		if (opt.isEmpty())
			throw new NoAccountFoundException("No accounts found with account number " + number);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Account found with account number " + number);
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<List<Account>> getAccountBySorted(String fieldName) {
		List<Account> accounts = accountRepository.findAll(Sort.by(fieldName).ascending());
		ResponseStructure<List<Account>> res = new ResponseStructure<List<Account>>();
		if (accounts.isEmpty())
			throw new NoAccountFoundException("No accounts found");
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Displaying all the accounts sorted by " + fieldName);
			res.setData(accounts);
			return res;
		}
	}

}
