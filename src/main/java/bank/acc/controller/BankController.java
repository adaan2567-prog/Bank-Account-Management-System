package bank.acc.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Address;
import bank.acc.entity.Bank;
import bank.acc.service.BankService;

@RestController
public class BankController {

	@Autowired
	private BankService bankService;

	@PostMapping("/bank")
	public ResponseEntity<ResponseStructure<Bank>> saveBank(@RequestBody Bank bank) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.saveBankRecord(bank), HttpStatus.CREATED);
	}

	@GetMapping("/bank/all")
	public ResponseEntity<ResponseStructure<List<Bank>>> getAllBanks() {
		return new ResponseEntity<ResponseStructure<List<Bank>>>(bankService.getAllBankRecords(), HttpStatus.OK);
	}

	@GetMapping("/bank/{id}")
	public ResponseEntity<ResponseStructure<Bank>> getBankById(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.getBankRecordById(id), HttpStatus.OK);
	}

	@DeleteMapping("/bank/{id}")
	public ResponseEntity<ResponseStructure<Bank>> deleteBank(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.deleteBankRecordById(id), HttpStatus.OK);
	}

	@GetMapping("/bank/ifsc/{ifsc}")
	public ResponseEntity<ResponseStructure<Bank>> getBankByIfsc(@PathVariable String ifsc) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.getBankRecordByIfsc(ifsc), HttpStatus.OK);
	}

	@GetMapping("/bank/address/{addressId}")
	public ResponseEntity<ResponseStructure<Bank>> getBankByAddress(@PathVariable Integer addressId) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.getBankByAddressId(addressId), HttpStatus.OK);
	}

	@GetMapping("/bank/city/{city}")
	public ResponseEntity<ResponseStructure<List<Bank>>> getBankByCity(@PathVariable String city) {
		return new ResponseEntity<ResponseStructure<List<Bank>>>(bankService.getBankRecordByCity(city), HttpStatus.OK);
	}

	@GetMapping("/bank/contact/{contact}")
	public ResponseEntity<ResponseStructure<Bank>> getBankByContact(@PathVariable Long contact) {
		return new ResponseEntity<ResponseStructure<Bank>>(bankService.getBankRecordByContact(contact), HttpStatus.OK);
	}

	@GetMapping("/bank/page/sorted/{fieldname}/{pageNo}/{pageSize}")
	public ResponseEntity<ResponseStructure<Page<Bank>>> getBankByPaginationAndSorted(@PathVariable String fieldname,
			@PathVariable int pageNo, @PathVariable int pageSize) {
		return new ResponseEntity<ResponseStructure<Page<Bank>>>(
				bankService.getBankByPaginationSorted(fieldname, pageNo, pageSize), HttpStatus.OK);
	}

}
