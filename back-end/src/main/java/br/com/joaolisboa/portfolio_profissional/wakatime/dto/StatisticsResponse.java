package br.com.joaolisboa.portfolio_profissional.wakatime.dto;

import java.util.List;

/** Contrato de GET /api/wakatime: segundos e números; o front formata e traduz. */
public record StatisticsResponse(
        String range, String updatedAt, boolean isStale, boolean isSyncing,
        Overview overview, Ai ai,
        List<Language> languages, List<Project> projects, List<Framework> frameworks,
        List<DailyPoint> daily, List<MonthlyPoint> monthly,
        Environment environment) {

    /** O mesmo snapshot, com o updatedAt original, marcado como desatualizado. */
    public StatisticsResponse asStale() {
        return new StatisticsResponse(range, updatedAt, true, isSyncing, overview, ai,
                languages, projects, frameworks, daily, monthly, environment);
    }

    public record Overview(long totalSeconds, long dailyAverageSeconds, int activeDays, int totalDays,
                           int currentStreak, int longestStreak, TopProject topProject) {
    }

    public record TopProject(String name, long totalSeconds, double percent) {
    }

    public record Ai(boolean hasAiData, long aiAdditions, long humanAdditions, Double aiSharePercent,
                     int aiActiveDays, List<AiTool> tools) {
    }

    public record AiTool(String name, long aiAdditions, double percent) {
    }

    public record Language(String name, long totalSeconds, double percent, boolean isOther) {
    }

    public record Project(String name, long totalSeconds, double percent, boolean isPrivate,
                          boolean isOther) {
    }

    public record Framework(String name, int days) {
    }

    public record DailyPoint(String date, long totalSeconds, long codingSeconds, long aiCodingSeconds,
                             long otherSeconds) {
    }

    public record MonthlyPoint(String month, long totalSeconds, long codingSeconds, long aiCodingSeconds,
                               long otherSeconds) {
    }

    public record Environment(List<Usage> editors, List<Usage> operatingSystems) {
    }

    public record Usage(String name, long totalSeconds, double percent) {
    }
}
