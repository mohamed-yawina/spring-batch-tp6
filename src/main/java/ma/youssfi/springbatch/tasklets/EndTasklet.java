package ma.youssfi.springbatch.tasklets;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youssfi.springbatch.repositories.AccountRepository;
import ma.youssfi.springbatch.repositories.TransactionRepository;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EndTasklet implements Tasklet {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    public RepeatStatus execute(
            StepContribution contribution,
            ChunkContext chunkContext) {

        log.info("====================================");
        log.info("BILAN DU TRAITEMENT BATCH");
        log.info("====================================");

        log.info("Nombre de comptes : {}",
                accountRepository.count());

        log.info("Total des transactions en base : {}",
                transactionRepository.count());

        accountRepository.findAll().forEach(account ->
                log.info("Compte {} | Solde final : {}",
                        account.getId(),
                        account.getBalance())
        );

        log.info("FIN DU TRAITEMENT BATCH");

        return RepeatStatus.FINISHED;
    }
}