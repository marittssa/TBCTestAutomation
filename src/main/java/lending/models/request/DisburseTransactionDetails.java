package lending.models.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DisburseTransactionDetails {
    private Boolean performTransferToMerchant;
    private String description;
    private Long merchantId;
    private BigDecimal discountAmount;
    private Long loanAccId;
    private Long merchantAccId;
    private Boolean ignoreMerchantAccIdOwnershipValidation;
    private BigDecimal flittRate;
    private String flittDescription;
}
