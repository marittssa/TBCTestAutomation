package lending.models.response;

import lending.models.request.DisburseTransactionDetails;
import lending.models.request.PenaltyConfiguration;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.math.BigDecimal;
//import java.time.Instant;
import java.time.LocalDate;
import java.util.List;


/** Response of GET /v1/loans/{loanId}. */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoanDetailsResponse {

    private Long loanId;
    private Integer version;
    private String apmApplicationId;
    private String agreementNumber;
    private Integer productId;
    private Integer productSchemeId;
    private Integer productNumber;

    // date-time in the response ("2024-01-10T12:00:00Z"), unlike the date-only fields below
    private LocalDateTime registrationDate;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate firstPaymentDate;
    private LocalDate closeDate;
    private LocalDate calculationDate;
    private LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private String currency;
    private BigDecimal amount;
    private BigDecimal paymentAmount;
    private BigDecimal interestRate;
    private String status;

    private Boolean isRestructured;
    private Boolean isRefinanced;
    private Boolean isSoftWrittenOff;
    private Boolean hasProblemStatus;

    private Integer branchId;
    private String responsibleUserId;
    private Long customerId;

//    private LocalDateTime createdAt;
//    private LocalDateTime modifiedAt;

    // same shape as the request, so these two are reused
    private DisburseTransactionDetails disburseTransactionDetails;
    private PenaltyConfiguration penaltyConfiguration;

    private DepartmentResponse department;
    private List<Long> coborrowerIds;
    private List<ExtraExpenseResponse> extraExpenses;
    private List<PrePaymentConfigurationResponse> prePaymentConfiguration;
    private RepaymentScheduleConfigurationResponse repaymentScheduleConfiguration;
    private List<FeeConfigurationResponse> feeConfigurations;
    private List<LoanAttributeResponse> attributes;
}
