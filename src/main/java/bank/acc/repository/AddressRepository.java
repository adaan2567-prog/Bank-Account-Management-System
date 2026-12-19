package bank.acc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import bank.acc.entity.Address;

public interface AddressRepository extends JpaRepository<Address, Integer> {

	List<Address> findByCity(String city);

	List<Address> findByCityAndStreet(String city, String street);

	boolean existsByPincode(Integer pincode);

}
