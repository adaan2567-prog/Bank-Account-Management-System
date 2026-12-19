package bank.acc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bank.acc.entity.Account;
import bank.acc.entity.AccountType;

public interface AccountRepository extends JpaRepository<Account, Integer> {

	@Query("select a from Account a where a.bank.bankId= :id")
	List<Account> getAccountByBank(Integer id);
	
	List<Account> findByAccountType(AccountType accountType);
	
	List<Account> findByBalanceGreaterThan(Double balance);
	
	Optional<Account> findByAccountNumber(Long number);

	boolean existsByAccountNumber(Long number);

	boolean existsByBankBankId(Integer bankId);
}
