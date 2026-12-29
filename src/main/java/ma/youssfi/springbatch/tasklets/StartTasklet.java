package ma.youssfi.springbatch.tasklets;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StartTasklet implements Tasklet {

    @Override
    public RepeatStatus execute(
            StepContribution contribution,
            ChunkContext chunkContext) {

        log.info("====================================");
        log.info("DEBUT DU TRAITEMENT BATCH");
        log.info("====================================");

        ClassPathResource resource =
                new ClassPathResource("transactions.csv");

        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException(
                    "Le fichier transactions.csv est inaccessible"
            );
        }

        log.info("Fichier transactions.csv disponible");

        return RepeatStatus.FINISHED;
    }
}