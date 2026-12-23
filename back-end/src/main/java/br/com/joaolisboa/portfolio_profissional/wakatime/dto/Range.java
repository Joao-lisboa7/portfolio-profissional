package br.com.joaolisboa.portfolio_profissional.wakatime.dto;

import java.util.Arrays;
import java.util.Optional;

public enum Range {
    LAST_30_DAYS("last_30_days"),
    LAST_YEAR("last_year"),
    ALL_TIME("all_time");

    private final String value;

    Range(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static Optional<Range> of(String value) {
        return Arrays.stream(values()).filter(r -> r.value.equals(value)).findFirst();
    }
}
