package bank.acc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Component;

import bank.acc.entity.Address;
import bank.acc.entity.Bank;

@Component
public interface BankRepository extends JpaRepository<Bank, Integer> {

	Optional<Bank> findByIfsc(String ifsc);

	@Query("select b from Bank b where b.address.addressId = :add")
	Optional<Bank> getByAddressId(Integer add);

	@Query("select b from Bank b where b.address.city= :city")
	List<Bank> getBankByCity(String city);

	@Query("select b from Bank b where b.contact= :contact")
	Optional<Bank> getBankByContact(Long contact);

	boolean existsByIfsc(String ifsc);

	boolean existsByContact(Long contact);
}
