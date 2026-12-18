package lending.models.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PenaltyConfiguration {
    private Integer delinquencyConfigurationId;
    private Integer penaltyRuleId;
}
