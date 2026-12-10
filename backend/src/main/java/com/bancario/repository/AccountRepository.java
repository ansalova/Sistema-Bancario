
package com.bancario.repository;

import com.bancario.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByCustomer_Id(Long customerId);

    List<Account> findByCustomer_Id(Long customerId);
}
