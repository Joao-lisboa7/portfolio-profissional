package br.com.joaolisboa.portfolio_profissional.wakatime.client;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.AccountRange;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

@Component
public class RestWakatimeClient implements WakatimeClient {

    private static final Logger log = LoggerFactory.getLogger(RestWakatimeClient.class);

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
        AllTimeRange range = required(body.data(), "data").range();
        return new AccountRange(LocalDate.parse(range.startDate()), ZoneId.of(range.timezone()));
    }

    @Override
    public List<Day> summaries(LocalDate start, LocalDate end) {
        SummariesBody body = get(SummariesBody.class, "/users/current/summaries?start={start}&end={end}", start, end);
        List<SummaryDay> days = required(body.data(), "data");
        long requested = ChronoUnit.DAYS.between(start, end) + 1;
        if (days.size() != requested) {
            throw new IllegalStateException("WakaTime devolveu " + days.size() + " dias; pedidos " + requested);
        }
        return days.stream().map(RestWakatimeClient::toDay).toList();
    }

    @Override
    public boolean syncing(Range range) {
        try {
            ResponseEntity<StatsBody> response = call(StatsBody.class, "/users/current/stats/{range}", range.value());
            if (response.getStatusCode().value() == 202) {
                return true;
            }
            StatsData stats = required(required(response.getBody(), "corpo").data(), "data");
            return (stats.status() != null && !"ok".equals(stats.status()))
                    || Boolean.FALSE.equals(stats.upToDate());
        } catch (RuntimeException ex) {
            // As mensagens daqui e de call() não carregam corpo nem chave.
            log.warn("Estado de sincronização indisponível ({}): {}", range.value(), ex.getMessage());
            return false;
        }
    }

    private <T> T get(Class<T> type, String path, Object... variables) {
        ResponseEntity<T> response = call(type, path, variables);
        // 4xx e 5xx são lançados em call(); 202 (ainda calculando) e 3xx também não servem.
        if (response.getStatusCode().value() != 200) {
            throw new IllegalStateException("WakaTime respondeu " + response.getStatusCode().value());
        }
        return required(response.getBody(), "corpo");
    }

    private <T> ResponseEntity<T> call(Class<T> type, String path, Object... variables) {
        if (apiKey.isEmpty()) {
            throw new IllegalStateException("WAKATIME_API_KEY ausente");
        }
        try {
            return restClient.get().uri(path, variables)
                    .header(HttpHeaders.AUTHORIZATION, authorization())
                    .header(HttpHeaders.ACCEPT, "application/json")
                    .header(HttpHeaders.USER_AGENT, "portfolio-profissional/1.0")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (request, error) -> {
                        throw new IllegalStateException("WakaTime respondeu " + error.getStatusCode().value());
                    })
                    .toEntity(type);
        } catch (RestClientException | IllegalArgumentException ex) {
            // A mensagem original pode citar o corpo ou o header enviado, e com eles a chave: não é repassada.
            throw new IllegalStateException("Falha na chamada à WakaTime: " + ex.getClass().getSimpleName());
        }
    }

    private static <T> T required(T value, String what) {
        if (value == null) {
            throw new IllegalStateException("Resposta da WakaTime sem " + what);
        }
        return value;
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
                .map(i -> new Day.Item(named(i), orZero(i.totalSeconds()),
                        (long) orZero(i.aiAdditions()), (long) orZero(i.humanAdditions())))
                .toList();
    }

    private static String named(SummaryItem item) {
        if (item.name() == null || item.name().isBlank()) {
            throw new IllegalStateException("Item sem nome na resposta da WakaTime");
        }
        return item.name();
    }

    private static double orZero(Double value) {
        return value == null ? 0 : value;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record StatsBody(StatsData data) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record StatsData(String status, @JsonProperty("is_up_to_date") Boolean upToDate) {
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
