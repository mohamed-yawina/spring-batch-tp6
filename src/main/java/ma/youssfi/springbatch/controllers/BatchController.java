package ma.youssfi.springbatch.controllers;

import lombok.RequiredArgsConstructor;
import ma.youssfi.springbatch.repositories.AccountRepository;
import ma.youssfi.springbatch.repositories.TransactionRepository;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {

    private final JobOperator jobOperator;
    private final Job bankTransactionJob;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @PostMapping("/start")
    public synchronized Map<String, Object> startJob()
            throws Exception {

        JobParameters jobParameters =
                new JobParametersBuilder()
                        .addLong("timestamp",
                                System.currentTimeMillis())
                        .toJobParameters();

        JobExecution execution = jobOperator.start(
                bankTransactionJob,
                jobParameters
        );

        return Map.of(
                "jobName", bankTransactionJob.getName(),
                "executionId", execution.getId(),
                "status", execution.getStatus().toString(),
                "exitStatus",
                execution.getExitStatus().getExitCode()
        );
    }

    @GetMapping("/accounts")
    public Object getAccounts() {
        return accountRepository.findAll();
    }

    @GetMapping("/transactions/count")
    public Map<String, Long> countTransactions() {
        return Map.of(
                "totalTransactions",
                transactionRepository.count()
        );
    }
}