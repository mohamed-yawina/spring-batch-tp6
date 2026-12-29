package ma.youssfi.springbatch.config;

import ma.youssfi.springbatch.entities.BankAccount;
import ma.youssfi.springbatch.repositories.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initAccounts(
            AccountRepository accountRepository) {

        return args -> {

            if (!accountRepository.existsById(1L)) {
                accountRepository.save(
                        BankAccount.builder()
                                .id(1L)
                                .balance(new BigDecimal("10000.00"))
                                .build()
                );
            }

            if (!accountRepository.existsById(2L)) {
                accountRepository.save(
                        BankAccount.builder()
                                .id(2L)
                                .balance(new BigDecimal("20000.00"))
                                .build()
                );
            }

            System.out.println("=== Comptes bancaires initialises ===");

            accountRepository.findAll().forEach(account ->
                    System.out.println(
                            "Compte : " + account.getId()
                                    + " | Solde : " + account.getBalance()
                    )
            );
        };
    }
}