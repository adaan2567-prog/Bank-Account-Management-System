package bank.acc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Account;
import bank.acc.entity.AccountType;
import bank.acc.service.AccountService;

@RestController
public class AccountController {

	@Autowired
	private AccountService accountService;

	@PostMapping("/acc")
	public ResponseEntity<ResponseStructure<Account>> saveAcc(@RequestBody Account acc) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.saveAccount(acc), HttpStatus.CREATED);
	}

	@GetMapping("/acc/all")
	public ResponseEntity<ResponseStructure<List<Account>>> getAllAccounts() {
		return new ResponseEntity<ResponseStructure<List<Account>>>(accountService.getAllAccountRecords(),
				HttpStatus.OK);
	}

	@GetMapping("/acc/{id}")
	public ResponseEntity<ResponseStructure<Account>> getAccountById(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.getAccountRecordById(id), HttpStatus.OK);
	}

	@DeleteMapping("/acc/{id}")
	public ResponseEntity<ResponseStructure<Account>> deleteAccountById(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.deleteAcccountRecordById(id),
				HttpStatus.OK);
	}

	@PatchMapping("/acc/id/{id}/deposit/{amount}")
	public ResponseEntity<ResponseStructure<Account>> depositAmount(@PathVariable Integer id,
			@PathVariable Double amount) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.depositAmountInAcc(id, amount),
				HttpStatus.OK);
	}

	@PatchMapping("/acc/id/{id}/withdraw/{amount}")
	public ResponseEntity<ResponseStructure<Account>> withdrawAmount(@PathVariable Integer id,
			@PathVariable Double amount) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.withdrawAmountInAcc(id, amount),
				HttpStatus.OK);
	}

	@PatchMapping("/acc/id/{senderId}/transfer/id/{receiverId}/{amount}")
	public ResponseEntity<ResponseStructure<Account>> transferAmount(@PathVariable Integer senderId,
			@PathVariable Integer receiverId, @PathVariable Double amount) {
		return new ResponseEntity<ResponseStructure<Account>>(
				accountService.transferAmountTo(senderId, receiverId, amount), HttpStatus.OK);
	}

	@GetMapping("/acc/bank/{id}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBank(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<List<Account>>>(accountService.getAccountRecordsByBank(id),
				HttpStatus.OK);
	}

	@GetMapping("/acc/type/{type}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByType(@PathVariable AccountType type) {
		return new ResponseEntity<ResponseStructure<List<Account>>>(accountService.getAccountByAccountType(type),
				HttpStatus.OK);
	}

	@GetMapping("/acc/balance/{balance}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountByBalance(@PathVariable Double balance) {
		return new ResponseEntity<ResponseStructure<List<Account>>>(
				accountService.getAccountByBalanceGreaterThan(balance), HttpStatus.OK);
	}

	@GetMapping("/acc/accountNum/{number}")
	public ResponseEntity<ResponseStructure<Account>> getAccountByAccountNum(@PathVariable Long number) {
		return new ResponseEntity<ResponseStructure<Account>>(accountService.getAccountByAccountNumber(number),
				HttpStatus.OK);
	}

	@GetMapping("/acc/sort/{fieldName}")
	public ResponseEntity<ResponseStructure<List<Account>>> getAccountBySorted(@PathVariable String fieldName) {
		return new ResponseEntity<ResponseStructure<List<Account>>>(accountService.getAccountBySorted(fieldName),
				HttpStatus.OK);

	}

}
