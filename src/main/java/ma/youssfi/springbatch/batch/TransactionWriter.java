package ma.youssfi.springbatch.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youssfi.springbatch.entities.AccountTransaction;
import ma.youssfi.springbatch.entities.BankAccount;
import ma.youssfi.springbatch.entities.TransactionType;
import ma.youssfi.springbatch.repositories.AccountRepository;
import ma.youssfi.springbatch.repositories.TransactionRepository;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionWriter
        implements ItemWriter<AccountTransaction> {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public void write(
            Chunk<? extends AccountTransaction> chunk) {

        for (AccountTransaction transaction : chunk) {

            // 1. Eviter le double traitement
            if (transactionRepository.existsById(
                    transaction.getId())) {

                log.warn("Transaction deja traitee : {}",
                        transaction.getId());

                continue;
            }

            // 2. Recuperer le compte bancaire
            BankAccount account = accountRepository
                    .findById(transaction.getAccount().getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Compte bancaire introuvable"
                            ));

            BigDecimal oldBalance = account.getBalance();
            BigDecimal newBalance;

            // 3. Calculer le nouveau solde
            if (transaction.getType() == TransactionType.CREDIT) {

                newBalance = oldBalance.add(
                        transaction.getAmount());

            } else {

                newBalance = oldBalance.subtract(
                        transaction.getAmount());
            }

            // 4. Mettre a jour le compte
            account.setBalance(newBalance);
            accountRepository.save(account);

            // 5. Enregistrer la transaction
            transaction.setAccount(account);
            transactionRepository.save(transaction);

            // 6. Afficher le resultat
            log.info(
                    "Transaction {} | Compte {} | {} | "
                            + "Montant {} | Ancien solde {} | "
                            + "Nouveau solde {}",
                    transaction.getId(),
                    account.getId(),
                    transaction.getType(),
                    transaction.getAmount(),
                    oldBalance,
                    newBalance
            );
        }
    }
}