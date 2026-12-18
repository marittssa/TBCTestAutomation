package lending.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeeConfigurationResponse {
    private Long id;
    private Integer feeConfigurationId;
    private String type;
    private BigDecimal value;
}
