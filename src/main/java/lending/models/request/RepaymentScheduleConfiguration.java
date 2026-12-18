package lending.models.request;

import lending.enums.PaymentFrequency;
import lending.enums.ScheduleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentScheduleConfiguration {
    private Integer paymentDay;
    private Integer paymentCount;
    private PaymentFrequency paymentFrequency;
    private ScheduleType scheduleType;
}
