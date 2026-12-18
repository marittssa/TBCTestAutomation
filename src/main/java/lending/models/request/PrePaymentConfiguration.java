package lending.models.request;

import lending.enums.FundSourcesType;
import lending.enums.PaymentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrePaymentConfiguration {
    private PaymentType paymentType;
    private FundSourcesType fundSourcesType;
    private BigDecimal prepaymentRate;
}
