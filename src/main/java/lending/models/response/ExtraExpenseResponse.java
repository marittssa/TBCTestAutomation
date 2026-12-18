package lending.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExtraExpenseResponse {
    private Long id;
    private Integer configurationId;
    private BigDecimal amount;
    private LocalDate oneTimeExpenseDate;
}
