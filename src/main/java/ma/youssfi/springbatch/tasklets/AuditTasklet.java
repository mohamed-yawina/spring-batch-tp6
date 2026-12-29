package ma.youssfi.springbatch.tasklets;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youssfi.springbatch.entities.BankAccount;
import ma.youssfi.springbatch.repositories.AccountRepository;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditTasklet implements Tasklet {

    private final AccountRepository accountRepository;

    @Override
    public RepeatStatus execute(
            StepContribution contribution,
            ChunkContext chunkContext) {

        log.info("=== AUDIT DES COMPTES BANCAIRES ===");

        List<BankAccount> accounts =
                accountRepository.findAll();

        BigDecimal totalBalance = accounts.stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long negativeAccounts = accounts.stream()
                .filter(a -> a.getBalance().signum() < 0)
                .count();

        log.info("Nombre de comptes : {}", accounts.size());
        log.info("Solde bancaire global : {}", totalBalance);
        log.info("Comptes avec solde negatif : {}", negativeAccounts);
        log.info("Thread : {}", Thread.currentThread().getName());

        return RepeatStatus.FINISHED;
    }
}