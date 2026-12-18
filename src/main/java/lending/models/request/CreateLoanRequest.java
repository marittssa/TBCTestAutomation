package lending.models.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLoanRequest {

    private String apmApplicationId;
    private Integer productSchemeId;
    private String currency;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate registrationDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate firstPaymentDate;

    // Boolean wrapper on purpose: Lombok then generates getIsRestructured(),
    // so Jackson keeps the property name "isRestructured" (a primitive boolean would become "restructured")
    private Boolean isRestructured;
    private Boolean isRefinanced;

    private BigDecimal amount;
    private BigDecimal paymentAmount;
    private BigDecimal interestRate;

    private Integer branchId;
    private String responsibleUserId;
    private Long customerId;
    private List<Long> coborrowerIds;

    private List<PrePaymentConfiguration> prePaymentConfiguration;
    private Object extraExpenses;
    private PenaltyConfiguration penaltyConfiguration;
    private RepaymentScheduleConfiguration repaymentScheduleConfiguration;
    private DisburseTransactionDetails disburseTransactionDetails;
    private List<FeeConfiguration> feeConfigurations;
    private PtiAttributes ptiAttributes;
    private List<LoanAttribute> attributes;
}
