package lending.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentFrequency {
    MONTHLY("Monthly");

    private final String value;

    PaymentFrequency(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
