package lending.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum FundSourcesType {
    OTHER_BANK_RESOURCE("OtherBankResource"),
    CLIENT_RESOURCE("ClientResource");

    private final String value;

    FundSourcesType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
