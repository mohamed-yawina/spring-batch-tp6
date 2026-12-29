package ma.youssfi.springbatch.config;

import ma.youssfi.springbatch.batch.TransactionProcessor;
import ma.youssfi.springbatch.batch.TransactionWriter;
import ma.youssfi.springbatch.dto.CSVRow;
import ma.youssfi.springbatch.entities.AccountTransaction;
import ma.youssfi.springbatch.tasklets.*;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.job.flow.support.SimpleFlow;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {

    // STEP 1 : Demarrage

    @Bean
    public Step startStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            StartTasklet startTasklet) {

        return new StepBuilder("startStep", jobRepository)
                .tasklet(startTasklet, transactionManager)
                .build();
    }

    // STEP 2 : Traitement des transactions

    @Bean
    public Step transactionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<CSVRow> transactionItemReader,
            TransactionProcessor transactionProcessor,
            TransactionWriter transactionWriter) {

        return new StepBuilder("transactionStep", jobRepository)
                .<CSVRow, AccountTransaction>chunk(2)
                .transactionManager(transactionManager)
                .reader(transactionItemReader)
                .processor(transactionProcessor)
                .writer(transactionWriter)
                .build();
    }

    // STEP 3 : Statistiques

    @Bean
    public Step statisticsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            StatisticsTasklet statisticsTasklet) {

        return new StepBuilder("statisticsStep", jobRepository)
                .tasklet(statisticsTasklet, transactionManager)
                .build();
    }

    // STEP 4 : Audit bancaire

    @Bean
    public Step auditStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            AuditTasklet auditTasklet) {

        return new StepBuilder("auditStep", jobRepository)
                .tasklet(auditTasklet, transactionManager)
                .build();
    }

    // STEP 5 : Bilan final

    @Bean
    public Step endStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            EndTasklet endTasklet) {

        return new StepBuilder("endStep", jobRepository)
                .tasklet(endTasklet, transactionManager)
                .build();
    }

    // FLOW 1 : Statistiques

    @Bean
    public Flow statisticsFlow(
            @Qualifier("statisticsStep") Step statisticsStep) {

        return new FlowBuilder<SimpleFlow>("statisticsFlow")
                .start(statisticsStep)
                .build();
    }

    // FLOW 2 : Audit

    @Bean
    public Flow auditFlow(
            @Qualifier("auditStep") Step auditStep) {

        return new FlowBuilder<SimpleFlow>("auditFlow")
                .start(auditStep)
                .build();
    }

    // FLOW PARALLELE

    @Bean
    public Flow parallelFlow(
            @Qualifier("statisticsFlow") Flow statisticsFlow,
            @Qualifier("auditFlow") Flow auditFlow) {

        return new FlowBuilder<SimpleFlow>("parallelFlow")
                .split(new SimpleAsyncTaskExecutor("batch-parallel-"))
                .add(statisticsFlow, auditFlow)
                .build();
    }

    // JOB PRINCIPAL

    @Bean
    public Job bankTransactionJob(
            JobRepository jobRepository,
            @Qualifier("startStep") Step startStep,
            @Qualifier("transactionStep") Step transactionStep,
            @Qualifier("parallelFlow") Flow parallelFlow,
            @Qualifier("endStep") Step endStep) {

        return new JobBuilder("bankTransactionJob", jobRepository)
                .flow(startStep)
                .next(transactionStep)
                .next(parallelFlow)
                .next(endStep)
                .end()
                .build();
    }
}