package br.com.joaolisboa.portfolio_profissional.wakatime.client;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.AccountRange;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Base64;
import java.util.List;

@Component
public class RestWakatimeClient implements WakatimeClient {

    private final RestClient restClient;
    private final String apiKey;

    public RestWakatimeClient(
            @Value("${wakatime.api.base-url:https://wakatime.com/api/v1}") String baseUrl,
            @Value("${wakatime.api.key:}") String apiKey) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        var factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(30));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    public AccountRange accountRange() {
        AllTimeBody body = get(AllTimeBody.class, "/users/current/all_time_since_today");
        AllTimeRange range = body.data().range();
        return new AccountRange(LocalDate.parse(range.startDate()), ZoneId.of(range.timezone()));
    }

    @Override
    public List<Day> summaries(LocalDate start, LocalDate end) {
        SummariesBody body = get(SummariesBody.class, "/users/current/summaries?start={start}&end={end}", start, end);
        return body.data().stream().map(RestWakatimeClient::toDay).toList();
    }

    private <T> T get(Class<T> type, String path, Object... variables) {
        if (apiKey.isEmpty()) {
            throw new MissingKeyException();
        }
        T body = restClient.get().uri(path, variables)
                .header(HttpHeaders.AUTHORIZATION, authorization())
                .header(HttpHeaders.ACCEPT, "application/json")
                .header(HttpHeaders.USER_AGENT, "portfolio-profissional/1.0")
                .retrieve()
                .body(type);
        if (body == null) {
            throw new IllegalStateException("Resposta vazia da WakaTime");
        }
        return body;
    }

    private String authorization() {
        if (apiKey.startsWith("sec_") || apiKey.startsWith("waka_sec_")) {
            return "Bearer " + apiKey;
        }
        return "Basic " + Base64.getEncoder().encodeToString((apiKey + ":").getBytes(StandardCharsets.UTF_8));
    }

    private static Day toDay(SummaryDay day) {
        return new Day(
                LocalDate.parse(day.range().date()),
                day.grandTotal().totalSeconds(),
                categorySeconds(day, "Coding"),
                categorySeconds(day, "AI Coding"),
                items(day.languages()),
                items(day.projects()),
                items(day.editors()),
                items(day.operatingSystems()),
                items(day.dependencies()));
    }

    private static double categorySeconds(SummaryDay day, String name) {
        return items(day.categories()).stream()
                .filter(c -> name.equals(c.name()))
                .mapToDouble(Day.Item::totalSeconds)
                .sum();
    }

    private static List<Day.Item> items(List<SummaryItem> items) {
        if (items == null) {
            return List.of();
        }
        return items.stream()
                .map(i -> new Day.Item(i.name(), orZero(i.totalSeconds()),
                        (long) orZero(i.aiAdditions()), (long) orZero(i.humanAdditions())))
                .toList();
    }

    private static double orZero(Double value) {
        return value == null ? 0 : value;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record AllTimeBody(AllTimeData data) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record AllTimeData(AllTimeRange range) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record AllTimeRange(@JsonProperty("start_date") String startDate, String timezone) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SummariesBody(List<SummaryDay> data) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SummaryDay(
            SummaryRange range,
            @JsonProperty("grand_total") GrandTotal grandTotal,
            List<SummaryItem> categories,
            List<SummaryItem> languages,
            List<SummaryItem> projects,
            List<SummaryItem> editors,
            @JsonProperty("operating_systems") List<SummaryItem> operatingSystems,
            List<SummaryItem> dependencies) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SummaryRange(String date) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GrandTotal(@JsonProperty("total_seconds") Double totalSeconds) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record SummaryItem(
            String name,
            @JsonProperty("total_seconds") Double totalSeconds,
            @JsonProperty("ai_additions") Double aiAdditions,
            @JsonProperty("human_additions") Double humanAdditions) {
    }
}
