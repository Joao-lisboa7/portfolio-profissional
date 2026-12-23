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

    private final WakatimeClient client;
    private final Duration cacheTtl;
    private final List<String> privateProjects;
    private final Clock clock;
    private final Map<Range, CacheEntry> cache = new ConcurrentHashMap<>();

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

    public StatisticsResponse statistics(Range range) {
        CacheEntry cached = cache.get(range);
        if (cached != null && clock.instant().isBefore(cached.expiresAt())) {
            return cached.data();
        }
        try {
            StatisticsResponse response = fetch(range);
            cache.put(range, new CacheEntry(response, clock.instant().plus(cacheTtl)));
            return response;
        } catch (WakatimeClient.MissingKeyException ex) {
            log.error(ex.getMessage());
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Falha ao consultar WakaTime: {}", ex.getMessage());
            if (cached != null) {
                return cached.data();
            }
            // Mantém o comportamento anterior sem snapshot; DASH-08 (S2) troca por 502.
            return StatisticsAggregator.aggregate(range, List.of(), clock.instant(), this::isPublic);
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

    private record CacheEntry(StatisticsResponse data, Instant expiresAt) {
    }
}
