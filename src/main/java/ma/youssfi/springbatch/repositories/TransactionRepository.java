package ma.youssfi.springbatch.repositories;

import ma.youssfi.springbatch.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository
        extends JpaRepository<AccountTransaction, String> {
}