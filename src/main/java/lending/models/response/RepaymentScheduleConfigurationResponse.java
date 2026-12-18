package lending.models.response;

import lending.enums.PaymentFrequency;
import lending.enums.ScheduleType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RepaymentScheduleConfigurationResponse {
    private Integer paymentDay;
    private Integer paymentCount;
    private PaymentFrequency paymentFrequency;
    private ScheduleType scheduleType;
    private Integer loanTerm;
    private String accrualMethod;
    private Integer prolongableMaxTermMonth;
    private Boolean prolongable;
}
