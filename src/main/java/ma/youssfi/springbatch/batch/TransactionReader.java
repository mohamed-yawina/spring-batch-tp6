package ma.youssfi.springbatch.batch;

import ma.youssfi.springbatch.dto.CSVRow;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class TransactionReader {

    @Bean
    public FlatFileItemReader<CSVRow> transactionItemReader() {

        return new FlatFileItemReaderBuilder<CSVRow>()
                .name("transactionItemReader")
                .resource(new ClassPathResource("transactions.csv"))
                .linesToSkip(1)
                .delimited()
                .delimiter(",")
                .names(
                        "transactionId",
                        "accountId",
                        "amount",
                        "type"
                )
                .fieldSetMapper(fieldSet -> CSVRow.builder()
                        .transactionId(fieldSet.readString("transactionId"))
                        .accountId(fieldSet.readLong("accountId"))
                        .amount(fieldSet.readBigDecimal("amount"))
                        .type(fieldSet.readString("type"))
                        .build())
                .build();
    }
}