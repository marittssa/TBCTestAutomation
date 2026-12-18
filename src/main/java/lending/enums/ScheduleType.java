package lending.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ScheduleType {
    FLAT_RATE("FlatRate");

    private final String value;

    ScheduleType(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }
}
