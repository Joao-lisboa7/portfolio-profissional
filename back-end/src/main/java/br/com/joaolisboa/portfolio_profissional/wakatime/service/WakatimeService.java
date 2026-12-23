package br.com.joaolisboa.portfolio_profissional.wakatime.service;

import br.com.joaolisboa.portfolio_profissional.wakatime.client.WakatimeClient;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.AccountRange;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.StatisticsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WakatimeService {

    private static final Logger log = LoggerFactory.getLogger(WakatimeService.class);
    private static final int MAX_WINDOW_DAYS = 365;
    private static final Duration RETRY_DELAY = Duration.ofSeconds(60);

    private final WakatimeClient client;
    private final Duration cacheTtl;
    private final List<String> privateProjects;
    private final Clock clock;
    private final Map<Range, Entry> cache = new ConcurrentHashMap<>();

    @Autowired
    public WakatimeService(WakatimeClient client,
                           @Value("${wakatime.cache.ttl-minutes:180}") long ttlMinutes,
                           @Value("${WAKATIME_PRIVATE_PROJECTS:}") String privateProjects) {
        this(client, ttlMinutes, privateProjects, Clock.systemUTC());
    }

    public WakatimeService(WakatimeClient client, long ttlMinutes, String privateProjects, Clock clock) {
        this.client = client;
        this.cacheTtl = Duration.ofMinutes(ttlMinutes);
        this.privateProjects = Arrays.stream(privateProjects.split(","))
                .map(p -> p.trim().toLowerCase())
                .filter(p -> !p.isEmpty())
                .toList();
        this.clock = clock;
    }

    /**
     * Snapshot do período. Lança quando a busca falha e não há snapshot anterior.
     * Há uma busca por vez em cada período: quem esperou reaproveita o resultado ou a falha dela.
     */
    public StatisticsResponse statistics(Range range) {
        Entry entry = cache.computeIfAbsent(range, r -> new Entry());
        synchronized (entry) {
            Instant now = clock.instant();
            if (entry.snapshot != null && now.isBefore(entry.expiresAt)) {
                return entry.snapshot;
            }
            if (!now.isBefore(entry.retryAt)) {
                try {
                    entry.snapshot = fetch(range);
                    entry.expiresAt = clock.instant().plus(cacheTtl);
                    return entry.snapshot;
                } catch (RuntimeException ex) {
                    log.error("Falha ao consultar WakaTime ({}): {}", range.value(), ex.getMessage());
                    entry.retryAt = clock.instant().plus(RETRY_DELAY);
                }
            }
            if (entry.snapshot == null) {
                throw new IllegalStateException("Sem dados da WakaTime para " + range.value());
            }
            return entry.snapshot.asStale();
        }
    }

    private StatisticsResponse fetch(Range range) {
        AccountRange account = client.accountRange();
        LocalDate today = LocalDate.now(clock.withZone(account.timezone()));
        LocalDate start = switch (range) {
            case LAST_30_DAYS -> today.minusDays(29);
            case LAST_YEAR -> today.minusDays(364);
            case ALL_TIME -> account.startDate();
        };
        List<Day> days = new ArrayList<>();
        for (LocalDate from = start; !from.isAfter(today); from = from.plusDays(MAX_WINDOW_DAYS)) {
            LocalDate to = from.plusDays(MAX_WINDOW_DAYS - 1);
            days.addAll(client.summaries(from, to.isAfter(today) ? today : to));
        }
        Instant now = clock.instant();
        return StatisticsAggregator.aggregate(range, days, now, this::isPublic);
    }

    private boolean isPublic(String name) {
        String lower = name.toLowerCase();
        return privateProjects.stream().noneMatch(lower::contains);
    }

    /** Estado de um período; só é lido e escrito com o lock do próprio objeto. */
    private static final class Entry {
        private StatisticsResponse snapshot;
        private Instant expiresAt = Instant.MIN;
        private Instant retryAt = Instant.MIN;
    }
}
