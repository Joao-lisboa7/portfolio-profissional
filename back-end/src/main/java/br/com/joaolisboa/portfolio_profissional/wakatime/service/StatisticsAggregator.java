package br.com.joaolisboa.portfolio_profissional.wakatime.service;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.StatisticsResponse;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** Cálculo puro: soma os resumos diários no contrato da página. */
final class StatisticsAggregator {

    private static final int MAX_LANGUAGES = 7;
    private static final int MAX_PROJECTS = 8;

    private StatisticsAggregator() {
    }

    static StatisticsResponse aggregate(Range range, List<Day> days, Instant updatedAt, Set<String> publicNames) {
        double total = days.stream().mapToDouble(Day::totalSeconds).sum();
        int activeDays = (int) days.stream().filter(d -> d.totalSeconds() > 0).count();
        double average = activeDays == 0 ? 0 : total / activeDays;

        List<StatisticsResponse.Project> projects = projects(sum(days, Day::projects), publicNames);
        StatisticsResponse.TopProject topProject = projects.stream()
                .filter(p -> !p.isPrivate())
                .findFirst()
                .map(p -> new StatisticsResponse.TopProject(p.name(), p.totalSeconds(), p.percent()))
                .orElse(null);

        return new StatisticsResponse(
                range.value(), updatedAt.toString(), false, false,
                new StatisticsResponse.Overview(Math.round(total), Math.round(average), activeDays, days.size(),
                        0, 0, topProject),
                new StatisticsResponse.Ai(false, 0, 0, null, 0, List.of()),
                languages(sum(days, Day::languages)),
                projects,
                List.of(),
                List.of(),
                List.of(),
                new StatisticsResponse.Environment(
                        usage(sum(days, Day::editors)),
                        usage(sum(days, Day::operatingSystems))));
    }

    /** Segundos por nome em todos os dias, do maior para o menor. */
    private static List<Map.Entry<String, Double>> sum(List<Day> days, Function<Day, List<Day.Item>> list) {
        Map<String, Double> seconds = new LinkedHashMap<>();
        for (Day day : days) {
            for (Day.Item item : list.apply(day)) {
                seconds.merge(item.name(), item.totalSeconds(), Double::sum);
            }
        }
        return seconds.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .toList();
    }

    private static double total(List<Map.Entry<String, Double>> entries) {
        return entries.stream().mapToDouble(Map.Entry::getValue).sum();
    }

    private static List<StatisticsResponse.Language> languages(List<Map.Entry<String, Double>> entries) {
        double total = total(entries);
        double other = 0;
        List<StatisticsResponse.Language> result = new ArrayList<>();
        for (Map.Entry<String, Double> e : entries) {
            if (result.size() < MAX_LANGUAGES && !"Other".equalsIgnoreCase(e.getKey())) {
                result.add(new StatisticsResponse.Language(
                        e.getKey(), Math.round(e.getValue()), e.getValue() * 100 / total, false));
            } else {
                other += e.getValue();
            }
        }
        if (other > 0) {
            result.add(new StatisticsResponse.Language(null, Math.round(other), other * 100 / total, true));
        }
        return result;
    }

    private static List<StatisticsResponse.Project> projects(List<Map.Entry<String, Double>> entries,
                                                             Set<String> publicNames) {
        double total = total(entries);
        double hidden = 0;
        List<StatisticsResponse.Project> result = new ArrayList<>();
        for (Map.Entry<String, Double> e : entries) {
            if (publicNames.contains(e.getKey().toLowerCase(Locale.ROOT))) {
                result.add(new StatisticsResponse.Project(
                        e.getKey(), Math.round(e.getValue()), e.getValue() * 100 / total, false));
            } else {
                hidden += e.getValue();
            }
        }
        int room = hidden > 0 ? MAX_PROJECTS - 1 : MAX_PROJECTS;
        if (result.size() > room) {
            result.subList(room, result.size()).clear();
        }
        if (hidden > 0) {
            result.add(new StatisticsResponse.Project(null, Math.round(hidden), hidden * 100 / total, true));
        }
        return result;
    }

    private static List<StatisticsResponse.Usage> usage(List<Map.Entry<String, Double>> entries) {
        double total = total(entries);
        return entries.stream()
                .map(e -> new StatisticsResponse.Usage(
                        e.getKey(), Math.round(e.getValue()), e.getValue() * 100 / total))
                .toList();
    }
}
