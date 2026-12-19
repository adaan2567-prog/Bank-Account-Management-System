package bank.acc.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import bank.acc.dto.ResponseStructure;
import bank.acc.entity.Address;
import bank.acc.service.AddressService;

@RestController
public class AddressController {

	@Autowired
	private AddressService addService;

	@GetMapping("/address/{id}")
	public ResponseEntity<ResponseStructure<Address>> getAddressById(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Address>>(addService.getAddressRecordById(id), HttpStatus.OK);
	}

	@PatchMapping("/address/{id}")
	public ResponseEntity<ResponseStructure<Address>> updateAddress(@PathVariable Integer id,
			@RequestBody Map<String, Object> data) {
		return new ResponseEntity<ResponseStructure<Address>>(addService.updateAddressById(id, data), HttpStatus.OK);
	}

	@GetMapping("/address/city/{city}")
	public ResponseEntity<ResponseStructure<List<Address>>> getAddressByCity(@PathVariable String city) {
		return new ResponseEntity<ResponseStructure<List<Address>>>(addService.getAddressRecordsByCity(city),
				HttpStatus.OK);
	}

	@GetMapping("/address/city/{city}/{street}")
	public ResponseEntity<ResponseStructure<List<Address>>> getAddressByCityAndStreet(@PathVariable String city,
			@PathVariable String street) {
		return new ResponseEntity<ResponseStructure<List<Address>>>(
				addService.getAddressRecordsByCityAndStreet(city, street), HttpStatus.OK);
	}

	@GetMapping({ "/add/bank/{id}", "/address/bank/{id}" })
	public ResponseEntity<ResponseStructure<Address>> getAddressByBank(@PathVariable Integer id) {
		return new ResponseEntity<ResponseStructure<Address>>(addService.getAddressByBankId(id), HttpStatus.OK);
	}

}
