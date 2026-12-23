package br.com.joaolisboa.portfolio_profissional.wakatime.service;

import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Day;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.StatisticsResponse;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/** Cálculo puro: soma os resumos diários no contrato da página. */
final class StatisticsAggregator {

    private static final int MAX_LANGUAGES = 7;
    private static final int MAX_PROJECTS = 8;
    private static final int HEATMAP_DAYS = 365;
    private static final int MAX_FRAMEWORKS = 10;
    private static final int MIN_FRAMEWORK_DAYS = 3;

    private StatisticsAggregator() {
    }

    /** Os dias são todos os do período, e o mais recente é hoje no fuso da conta. */
    static StatisticsResponse aggregate(Range range, List<Day> unordered, Instant updatedAt, Set<String> publicNames,
                                        boolean syncing) {
        List<Day> days = unordered.stream().sorted(Comparator.comparing(Day::date)).toList();
        List<StatisticsResponse.DailyPoint> daily = daily(days);
        double total = days.stream().mapToDouble(Day::totalSeconds).sum();
        int activeDays = (int) days.stream().filter(d -> d.totalSeconds() > 0).count();
        double average = activeDays == 0 ? 0 : total / activeDays;

        List<StatisticsResponse.Project> projects = projects(sum(days, Day::projects), publicNames);
        StatisticsResponse.TopProject topProject = projects.stream()
                .filter(p -> !p.isPrivate() && !p.isOther())
                .findFirst()
                .map(p -> new StatisticsResponse.TopProject(p.name(), p.totalSeconds(), p.percent()))
                .orElse(null);

        return new StatisticsResponse(
                range.value(), updatedAt.toString(), false, syncing,
                new StatisticsResponse.Overview(Math.round(total), Math.round(average), activeDays, days.size(),
                        currentStreak(days), longestStreak(days), topProject),
                ai(days),
                languages(sum(days, Day::languages)),
                projects,
                frameworks(days),
                daily.subList(Math.max(0, daily.size() - HEATMAP_DAYS), daily.size()),
                range == Range.LAST_30_DAYS ? List.of() : monthly(days),
                new StatisticsResponse.Environment(
                        usage(sum(days, Day::editors)),
                        usage(sum(days, Day::operatingSystems))));
    }

    /**
     * Um ponto por dia. Cada série é arredondada sobre o acumulado, não dia a dia: assim a soma dos pontos
     * fecha exatamente com o total arredondado, sem acumular erro.
     */
    private static List<StatisticsResponse.DailyPoint> daily(List<Day> days) {
        Rounder total = new Rounder();
        Rounder coding = new Rounder();
        Rounder ai = new Rounder();
        return days.stream().map(d -> {
            long t = total.next(d.totalSeconds());
            long c = coding.next(d.codingSeconds());
            long a = ai.next(d.aiCodingSeconds());
            return new StatisticsResponse.DailyPoint(d.date().toString(), t, c, a, Math.max(0, t - c - a));
        }).toList();
    }

    private static final class Rounder {
        private double sum;
        private long rounded;

        long next(double seconds) {
            sum += seconds;
            long previous = rounded;
            rounded = Math.round(sum);
            return rounded - previous;
        }
    }

    /** Meses em ordem, somando os pontos diários para que as duas séries fechem entre si. */
    private static List<StatisticsResponse.MonthlyPoint> monthly(List<Day> days) {
        Map<String, StatisticsResponse.MonthlyPoint> months = new LinkedHashMap<>();
        for (StatisticsResponse.DailyPoint d : daily(days)) {
            String month = YearMonth.from(LocalDate.parse(d.date())).toString();
            months.merge(month,
                    new StatisticsResponse.MonthlyPoint(month, d.totalSeconds(), d.codingSeconds(),
                            d.aiCodingSeconds(), d.otherSeconds()),
                    (a, b) -> new StatisticsResponse.MonthlyPoint(month,
                            a.totalSeconds() + b.totalSeconds(),
                            a.codingSeconds() + b.codingSeconds(),
                            a.aiCodingSeconds() + b.aiCodingSeconds(),
                            a.otherSeconds() + b.otherSeconds()));
        }
        return List.copyOf(months.values());
    }

    private static int longestStreak(List<Day> days) {
        int longest = 0;
        int run = 0;
        for (Day day : days) {
            run = day.totalSeconds() > 0 ? run + 1 : 0;
            longest = Math.max(longest, run);
        }
        return longest;
    }

    /** Termina hoje, ou ontem enquanto hoje ainda está zerado. */
    private static int currentStreak(List<Day> days) {
        int end = days.size() - 1;
        if (end >= 0 && days.get(end).totalSeconds() <= 0) {
            end--;
        }
        int streak = 0;
        while (end >= 0 && days.get(end).totalSeconds() > 0) {
            streak++;
            end--;
        }
        return streak;
    }

    /** Linhas somadas sobre os editores de cada dia, a mesma base da lista de ferramentas. */
    private static StatisticsResponse.Ai ai(List<Day> days) {
        long aiLines = 0;
        long humanLines = 0;
        int aiDays = 0;
        Map<String, Long> aiLinesByEditor = new LinkedHashMap<>();
        for (Day day : days) {
            long today = 0;
            for (Day.Item editor : day.editors()) {
                today += editor.aiAdditions();
                humanLines += editor.humanAdditions();
                if (editor.aiAdditions() > 0) {
                    aiLinesByEditor.merge(editor.name(), editor.aiAdditions(), Long::sum);
                }
            }
            aiLines += today;
            if (today > 0 || day.aiCodingSeconds() > 0) {
                aiDays++;
            }
        }
        long listed = aiLinesByEditor.values().stream().mapToLong(Long::longValue).sum();
        List<StatisticsResponse.AiTool> tools = aiLinesByEditor.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .map(e -> new StatisticsResponse.AiTool(e.getKey(), e.getValue(), e.getValue() * 100.0 / listed))
                .toList();
        long lines = aiLines + humanLines;
        Double share = lines == 0 ? null : aiLines * 100.0 / lines;
        return new StatisticsResponse.Ai(lines > 0, aiLines, humanLines, share, aiDays, tools);
    }

    /** Dias distintos em que cada tecnologia do catálogo apareceu; abaixo do mínimo, o sinal é fraco demais. */
    private static List<StatisticsResponse.Framework> frameworks(List<Day> days) {
        Map<String, Integer> daysByTechnology = new TreeMap<>();
        for (Day day : days) {
            day.dependencies().stream()
                    .map(d -> FrameworkCatalog.recognize(d.name()))
                    .flatMap(Optional::stream)
                    .distinct()
                    .forEach(label -> daysByTechnology.merge(label, 1, Integer::sum));
        }
        return daysByTechnology.entrySet().stream()
                .filter(e -> e.getValue() >= MIN_FRAMEWORK_DAYS)
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(MAX_FRAMEWORKS)
                .map(e -> new StatisticsResponse.Framework(e.getKey(), e.getValue()))
                .toList();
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

    /**
     * No máximo {@value #MAX_PROJECTS} itens: os autorizados por tempo, depois a soma dos que não cabem
     * (isOther) e a soma dos não autorizados (isPrivate).
     */
    private static List<StatisticsResponse.Project> projects(List<Map.Entry<String, Double>> entries,
                                                             Set<String> publicNames) {
        List<Map.Entry<String, Double>> visible = new ArrayList<>();
        double hidden = 0;
        for (Map.Entry<String, Double> e : entries) {
            if (publicNames.contains(e.getKey().toLowerCase(Locale.ROOT))) {
                visible.add(e);
            } else {
                hidden += e.getValue();
            }
        }
        int room = hidden > 0 ? MAX_PROJECTS - 1 : MAX_PROJECTS;
        int named = visible.size() > room ? room - 1 : visible.size();
        double other = total(visible.subList(named, visible.size()));

        double total = total(entries);
        Rounder seconds = new Rounder();
        List<StatisticsResponse.Project> result = new ArrayList<>();
        for (Map.Entry<String, Double> e : visible.subList(0, named)) {
            result.add(new StatisticsResponse.Project(
                    e.getKey(), seconds.next(e.getValue()), e.getValue() * 100 / total, false, false));
        }
        if (other > 0) {
            result.add(new StatisticsResponse.Project(null, seconds.next(other), other * 100 / total, false, true));
        }
        if (hidden > 0) {
            result.add(new StatisticsResponse.Project(null, seconds.next(hidden), hidden * 100 / total, true, false));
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
