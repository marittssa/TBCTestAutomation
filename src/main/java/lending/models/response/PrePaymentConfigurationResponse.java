package lending.models.response;

import lending.enums.FundSourcesType;
import lending.enums.PaymentType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrePaymentConfigurationResponse {
    private PaymentType paymentType;
    private FundSourcesType fundSourcesType;
    private BigDecimal prepaymentRate;
    private Integer forgivenMonthsCount;
    private String forgivenMonthAppliedOn;
}
