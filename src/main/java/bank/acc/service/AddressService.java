package bank.acc.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.security.auth.login.AccountNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Address;
import bank.acc.entity.Bank;
import bank.acc.exception.AddressNotFoundException;
import bank.acc.exception.BankNotFoundException;
import bank.acc.exception.InvalidInputException;
import bank.acc.repository.AddressRepository;
import bank.acc.repository.BankRepository;

@Service
public class AddressService {

	@Autowired
	private AddressRepository addRepo;

	@Autowired
	private BankRepository bankRepo;

	public ResponseStructure<Address> getAddressRecordById(Integer id) {

		Optional<Address> opt = addRepo.findById(id);
		ResponseStructure<Address> res = new ResponseStructure<Address>();

		if (opt.isEmpty())
			throw new AddressNotFoundException("No address found with id as " + id);
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Address retrieved with id " + id);
			res.setData(opt.get());
			return res;
		}
	}

	public ResponseStructure<Address> updateAddressById(Integer id, Map<String, Object> data) {
		Optional<Address> opt = addRepo.findById(id);
		ResponseStructure<Address> res = new ResponseStructure<Address>();
		if (opt.isEmpty())
			throw new AddressNotFoundException("No address found with id as " + id);
		else {
			Address add = opt.get();

			for (Map.Entry<String, Object> entry : data.entrySet()) {
				String key = entry.getKey();
				Object value = entry.getValue();

				switch (key) {
				case "street":
					add.setStreet((String) value);
					break;

				case "city":
					add.setCity((String) value);
					break;

				case "state":
					add.setState((String) value);
					break;

				case "pincode":
					add.setPincode((Integer) value);
					break;

				default:
					throw new InvalidInputException("Invalid Input!!, Check the field you provided");
				}
			}
			addRepo.save(add);
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Address with id " + id + " updated successfully");
			res.setData(add);
		}
		return res;
	}

	public ResponseStructure<List<Address>> getAddressRecordsByCity(String city) {
		List<Address> adds = addRepo.findByCity(city);
		ResponseStructure<List<Address>> res = new ResponseStructure<List<Address>>();
		if (adds.isEmpty())
			throw new AddressNotFoundException("No address found");
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("All the addresses of city " + city);
			res.setData(adds);
			return res;
		}
	}

	public ResponseStructure<List<Address>> getAddressRecordsByCityAndStreet(String city, String street) {
		List<Address> adds = addRepo.findByCityAndStreet(city, street);
		ResponseStructure<List<Address>> res = new ResponseStructure<List<Address>>();
		if (adds.isEmpty())
			throw new AddressNotFoundException("No address found");
		else {
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("All the address of city " + city + " and street " + street);
			res.setData(adds);
			return res;
		}
	}

	public ResponseStructure<Address> getAddressByBankId(Integer id) {
		Optional<Bank> opt = bankRepo.findById(id);
		ResponseStructure<Address> res = new ResponseStructure<Address>();
		if (opt.isEmpty())
			throw new BankNotFoundException("No bank found with id " + id);
		else {
			Bank bank = opt.get();
			Address add = bank.getAddress();
			res.setStatusCode(HttpStatus.OK.value());
			res.setMessage("Address retrieved successfully");
			res.setData(add);
			return res;
		}
	}

}
