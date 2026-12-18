package lending.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentType {
    FULL_PRE_PAYMENT("FullPrePayment"),
    PARTIAL_PRE_PAYMENT("PartialPrePayment");

    private final String value;

    PaymentType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
