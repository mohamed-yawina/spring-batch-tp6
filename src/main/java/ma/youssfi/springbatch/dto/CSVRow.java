package ma.youssfi.springbatch.dto;

import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CSVRow {

    private String transactionId;
    private Long accountId;
    private BigDecimal amount;
    private String type;
}