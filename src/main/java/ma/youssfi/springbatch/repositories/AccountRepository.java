package ma.youssfi.springbatch.repositories;

import ma.youssfi.springbatch.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository
        extends JpaRepository<BankAccount, Long> {
}