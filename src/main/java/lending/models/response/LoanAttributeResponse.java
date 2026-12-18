package lending.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoanAttributeResponse {
    private String code;
    private String value;
    private String name;
    private String dataType;
    // Boolean wrapper -> Lombok getter getIsRequired -> JSON property stays "isRequired"
    private Boolean isRequired;
}
