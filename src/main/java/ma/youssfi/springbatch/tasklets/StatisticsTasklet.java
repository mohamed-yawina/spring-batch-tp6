package ma.youssfi.springbatch.tasklets;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youssfi.springbatch.entities.AccountTransaction;
import ma.youssfi.springbatch.entities.TransactionType;
import ma.youssfi.springbatch.repositories.TransactionRepository;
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
public class StatisticsTasklet implements Tasklet {

    private final TransactionRepository transactionRepository;

    @Override
    public RepeatStatus execute(
            StepContribution contribution,
            ChunkContext chunkContext) {

        log.info("=== STATISTIQUES DES TRANSACTIONS ===");

        List<AccountTransaction> transactions =
                transactionRepository.findAll();

        BigDecimal totalCredits = transactions.stream()
                .filter(t -> t.getType() == TransactionType.CREDIT)
                .map(AccountTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebits = transactions.stream()
                .filter(t -> t.getType() == TransactionType.DEBIT)
                .map(AccountTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.info("Nombre de transactions : {}", transactions.size());
        log.info("Total des credits : {}", totalCredits);
        log.info("Total des debits : {}", totalDebits);
        log.info("Thread : {}", Thread.currentThread().getName());

        return RepeatStatus.FINISHED;
    }
}