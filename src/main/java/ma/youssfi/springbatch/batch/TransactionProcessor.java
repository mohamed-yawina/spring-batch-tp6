package ma.youssfi.springbatch.batch;

import lombok.RequiredArgsConstructor;
import ma.youssfi.springbatch.dto.CSVRow;
import ma.youssfi.springbatch.entities.AccountTransaction;
import ma.youssfi.springbatch.entities.BankAccount;
import ma.youssfi.springbatch.entities.TransactionType;
import ma.youssfi.springbatch.repositories.AccountRepository;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class TransactionProcessor
        implements ItemProcessor<CSVRow, AccountTransaction> {

    private final AccountRepository accountRepository;

    @Override
    public AccountTransaction process(CSVRow item) {

        // 1. Vérifier l'identifiant
        if (item.getTransactionId() == null
                || item.getTransactionId().isBlank()) {

            throw new IllegalArgumentException(
                    "Identifiant de transaction obligatoire"
            );
        }

        // 2. Vérifier le montant
        if (item.getAmount() == null
                || item.getAmount().signum() < 0) {

            throw new IllegalArgumentException(
                    "Montant invalide : " + item.getAmount()
            );
        }

        // 3. Vérifier l'identifiant du compte
        if (item.getAccountId() == null) {
            throw new IllegalArgumentException(
                    "Identifiant du compte obligatoire"
            );
        }

        // 4. Vérifier l'existence du compte
        BankAccount account = accountRepository
                .findById(item.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Compte introuvable : "
                                + item.getAccountId()
                ));

        // 5. Vérifier le type de transaction
        if (item.getType() == null || item.getType().isBlank()) {
            throw new IllegalArgumentException(
                    "Type de transaction obligatoire"
            );
        }

        TransactionType type;

        try {
            type = TransactionType.valueOf(
                    item.getType().trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Type de transaction invalide : "
                            + item.getType(), e
            );
        }

        // 6. Transformer le DTO en entité JPA
        return AccountTransaction.builder()
                .id(item.getTransactionId().trim())
                .amount(item.getAmount())
                .type(type)
                .account(account)
                .build();
    }
}