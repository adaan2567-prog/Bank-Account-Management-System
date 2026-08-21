package bank.acc.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Address;
import bank.acc.entity.Bank;
import bank.acc.exception.AddressNotFoundException;
import bank.acc.exception.BankNotFoundException;
import bank.acc.exception.DuplicateException;
import bank.acc.exception.InvalidContactException;
import bank.acc.exception.InvalidPincodeException;
import bank.acc.exception.NoRecordAvailableException;
import bank.acc.repository.AddressRepository;
import bank.acc.repository.BankRepository;

@Service
public class BankService {

	@Autowired
	private BankRepository bankRepo;

	@Autowired
	private AddressRepository addressRepo;

	public ResponseStructure<Bank> saveBankRecord(Bank bank) {

		if (String.valueOf(bank.getContact()).length() != 10) {
			throw new InvalidContactException("Invalid Contact details!! Contact must be exactly 10 digits");
		}

		if (String.valueOf(bank.getAddress().getPincode()).length() != 6) {
			throw new InvalidPincodeException("Invalid pincode!!");
		}

		if (bankRepo.existsByContact(bank.getContact()))
			throw new DuplicateException("Duplicate contact!!, Contact already exists in DB");

		if (bankRepo.existsByIfsc(bank.getIfsc()))
			throw new DuplicateException("Duplicate ifsc!!, ifsc already exists in DB");

		if (addressRepo.existsByPincode(bank.getAddress().getPincode()))
			throw new DuplicateException("Duplicate pincode!!, pincode already exists in DB");

		ResponseStructure<Bank> res = new ResponseStructure<>();
		res.setStatusCode(HttpStatus.CREATED.value());
		res.setMessage("Bank record saved successfully");
		res.setData(bankRepo.save(bank));

		return res;
	}

	public ResponseStructure<List<Bank>> getAllBankRecords() {
		ResponseStructure<List<Bank>> res = new ResponseStructure<List<Bank>>();
		res.setStatusCode(HttpStatus.OK.value());
		res.setMessage("All Bank records retrieved successfully");
		res.setData(bankRepo.findAll());
		return res;
	}

	public ResponseStructure<Bank> getBankRecordById(Integer id) {
		Optional<Bank> opt = bankRepo.findById(id);
		ResponseStructure<Bank> res = new ResponseStructure<Bank>();
		if (opt.isEmpty())
			throw new BankNotFoundException("Bank not found with id " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Bank record retrieved successfully with id " + id);
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<Bank> deleteBankRecordById(Integer id) {
		Optional<Bank> opt = bankRepo.findById(id);
		ResponseStructure<Bank> res = new ResponseStructure<Bank>();
		if (opt.isEmpty())
			throw new BankNotFoundException("Bank not found with id " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Bank record deleted successfully with id " + id);
			bankRepo.delete(opt.get());
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<Bank> getBankRecordByIfsc(String ifsc) {
		Optional<Bank> opt = bankRepo.findByIfsc(ifsc);
		ResponseStructure<Bank> res = new ResponseStructure<Bank>();
		if (opt.isEmpty())
			throw new BankNotFoundException("Bank not found with ifsc" + ifsc);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Bank record retrieved successfully with ifsc " + ifsc);
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<Bank> getBankByAddressId(Integer id) {
		Optional<Bank> bank = bankRepo.getByAddressId(id);
		ResponseStructure<Bank> res = new ResponseStructure<>();

		if (bank.isEmpty())
			throw new BankNotFoundException("No bank found with the address id as " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Bank retrieved with address id " + id + " successfully");
			res.setData(bank.get());
			return res;
		}
	}

	public ResponseStructure<List<Bank>> getBankRecordByCity(String city) {
		List<Bank> banks = bankRepo.getBankByCity(city);
		ResponseStructure<List<Bank>> res = new ResponseStructure<List<Bank>>();
		if (banks.isEmpty())
			throw new BankNotFoundException("No banks found in city " + city);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Banks retrieved from city " + city + " successfully");
			res.setData(banks);
			return res;
		}
	}

	public ResponseStructure<Bank> getBankRecordByContact(Long contact) {
		if (String.valueOf(contact).length() != 10)
			throw new InvalidContactException("Invalid contact number");
		else {
			Optional<Bank> opt = bankRepo.getBankByContact(contact);
			ResponseStructure<Bank> res = new ResponseStructure<Bank>();
			if (opt.isEmpty())
				throw new BankNotFoundException("No bank found for contact " + contact);
			else {
				res.setStatusCode(HttpStatus.OK.value());
				res.setMessage("Bank details retrieved suc====-cessfully for contact " + contact);
				res.setData(opt.get());
				return res;
			}
		}
	}

	public ResponseStructure<Page<Bank>> getBankByPaginationSorted(String fieldname, int pageno, int pagesize) {
		Page<Bank> banks = bankRepo.findAll(PageRequest.of(pageno, pagesize, Sort.by(fieldname).ascending()));
		ResponseStructure<Page<Bank>> res = new ResponseStructure<Page<Bank>>();
		if (banks.isEmpty())
			throw new NoRecordAvailableException("no records to display");
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Displaying records");
			res.setData(banks);
			return res;
		}
	}

}
