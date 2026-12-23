package br.com.joaolisboa.portfolio_profissional.wakatime;

import br.com.joaolisboa.portfolio_profissional.wakatime.client.RestWakatimeClient;
import br.com.joaolisboa.portfolio_profissional.wakatime.controller.WakatimeController;
import br.com.joaolisboa.portfolio_profissional.wakatime.service.WakatimeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static br.com.joaolisboa.portfolio_profissional.wakatime.FakeWakatime.day;
import static br.com.joaolisboa.portfolio_profissional.wakatime.FakeWakatime.list;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class WakatimeApiTest {

    /** 01:00 UTC do dia 22 ainda é dia 21 no fuso da conta (America/Sao_Paulo). */
    private final MovableClock clock = new MovableClock(Instant.parse("2026-12-22T01:00:00Z"));
    private static final LocalDate TODAY = LocalDate.parse("2026-12-21");
    private FakeWakatime wakatime;

    @BeforeEach
    void start() throws IOException {
        wakatime = new FakeWakatime();
    }

    @AfterEach
    void stop() {
        wakatime.close();
    }

    private MockMvc api(String key, String privateProjects) {
        var service = new WakatimeService(new RestWakatimeClient(wakatime.url(), key), 180, privateProjects, clock);
        return MockMvcBuilders.standaloneSetup(new WakatimeController(service)).build();
    }

    private MockMvc api() {
        return api("waka_test", "");
    }

    @Test
    @DisplayName("DASH-01 responde 200 para last_30_days, last_year e all_time")
    void answersEachRange() throws Exception {
        MockMvc api = api();
        for (String range : List.of("last_30_days", "last_year", "all_time")) {
            api.perform(get("/api/wakatime").param("range", range))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.range").value(range))
                    .andExpect(jsonPath("$.updatedAt").value("2026-12-22T01:00:00Z"));
        }
    }

    @Test
    @DisplayName("DASH-01 sem range usa last_30_days, contado no fuso da conta")
    void defaultsToLast30Days() throws Exception {
        api().perform(get("/api/wakatime"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.range").value("last_30_days"))
                .andExpect(jsonPath("$.overview.totalDays").value(30));
        assertEquals("/api/v1/users/current/summaries?start=2026-11-22&end=2026-12-21",
                wakatime.summaryRequests().getFirst());
    }

    @Test
    @DisplayName("DASH-01 o contrato novo traz todos os campos, sem textos de duração nem rótulos")
    void answersTheNewContract() throws Exception {
        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.isStale").value(false))
                .andExpect(jsonPath("$.isSyncing").value(false))
                .andExpect(jsonPath("$.overview.topProject").isEmpty())
                .andExpect(jsonPath("$.ai.hasAiData").value(false))
                .andExpect(jsonPath("$.ai.aiSharePercent").isEmpty())
                .andExpect(jsonPath("$.ai.tools").isEmpty())
                .andExpect(jsonPath("$.frameworks").isEmpty())
                .andExpect(jsonPath("$.daily").isEmpty())
                .andExpect(jsonPath("$.monthly").isEmpty())
                .andExpect(jsonPath("$.environment.operatingSystems").isEmpty())
                .andExpect(jsonPath("$.timeline").doesNotExist())
                .andExpect(jsonPath("$.aiMetrics").doesNotExist());
    }

    @Test
    @DisplayName("DASH-02 tempo total e média por dia ativo saem da soma dos resumos diários")
    void sumsTotalTime() throws Exception {
        wakatime.days.put(TODAY, day(100.4, ""));
        wakatime.days.put(TODAY.minusDays(3), day(200.4, ""));
        wakatime.days.put(TODAY.minusDays(30), day(9999, ""));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.overview.totalSeconds").value(301))
                .andExpect(jsonPath("$.overview.activeDays").value(2))
                .andExpect(jsonPath("$.overview.dailyAverageSeconds").value(150));
    }

    @Test
    @DisplayName("DASH-02 linguagens somadas por dia: 7 maiores e o resto, com Other, no item isOther")
    void sumsLanguages() throws Exception {
        wakatime.days.put(TODAY, day(0, list("languages",
                "Java", 500, "TypeScript", 90, "CSS", 80, "HTML", 70, "Other", 1000, "SQL", 60)));
        wakatime.days.put(TODAY.minusDays(1), day(0, list("languages",
                "TypeScript", 910, "JSON", 50, "YAML", 40, "XML", 30, "Markdown", 20)));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.languages.length()").value(8))
                .andExpect(jsonPath("$.languages[0].name").value("TypeScript"))
                .andExpect(jsonPath("$.languages[0].totalSeconds").value(1000))
                .andExpect(jsonPath("$.languages[0].isOther").value(false))
                .andExpect(jsonPath("$.languages[1].name").value("Java"))
                .andExpect(jsonPath("$.languages[7].isOther").value(true))
                .andExpect(jsonPath("$.languages[7].name").isEmpty())
                .andExpect(jsonPath("$.languages[7].totalSeconds").value(1050))
                .andExpect(jsonPath("$.languages[7].percent").value(1050 * 100.0 / 2850));
    }

    @Test
    @DisplayName("DASH-02 projetos, editores e sistemas operacionais somados entre os dias")
    void sumsProjectsAndEnvironment() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "portfolio", 100, "api", 150) + ","
                + list("editors", "VS Code", 60) + "," + list("operating_systems", "Windows", 60)));
        wakatime.days.put(TODAY.minusDays(1), day(0, list("projects", "portfolio", 200) + ","
                + list("editors", "VS Code", 30, "Claude Code", 30) + "," + list("operating_systems", "Linux", 20)));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects[0].name").value("portfolio"))
                .andExpect(jsonPath("$.projects[0].totalSeconds").value(300))
                .andExpect(jsonPath("$.projects[0].isPrivate").value(false))
                .andExpect(jsonPath("$.projects[1].name").value("api"))
                .andExpect(jsonPath("$.overview.topProject.name").value("portfolio"))
                .andExpect(jsonPath("$.overview.topProject.percent").value(300 * 100.0 / 450))
                .andExpect(jsonPath("$.environment.editors[0].name").value("VS Code"))
                .andExpect(jsonPath("$.environment.editors[0].totalSeconds").value(90))
                .andExpect(jsonPath("$.environment.editors[0].percent").value(75.0))
                .andExpect(jsonPath("$.environment.operatingSystems[0].name").value("Windows"))
                .andExpect(jsonPath("$.environment.operatingSystems[1].totalSeconds").value(20));
    }

    @Test
    @DisplayName("DASH-02 a lista de projetos tem no máximo 8 itens")
    void limitsProjects() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "p1", 10, "p2", 9, "p3", 8, "p4", 7, "p5", 6,
                "p6", 5, "p7", 4, "p8", 3, "p9", 2, "secret", 1)));

        api("waka_test", "secret").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects.length()").value(8))
                .andExpect(jsonPath("$.projects[6].name").value("p7"))
                .andExpect(jsonPath("$.projects[7].isPrivate").value(true));
    }

    @Test
    @DisplayName("DASH-03 qualquer outro range responde 400 sem chamar a WakaTime")
    void rejectsUnknownRange() throws Exception {
        MockMvc api = api();
        for (String range : List.of("last_7_days", "LAST_YEAR", " ", "all_time/../x")) {
            api.perform(get("/api/wakatime").param("range", range))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().string(""));
        }
        assertTrue(wakatime.requests.isEmpty(), wakatime.requests.toString());
    }

    @Test
    @DisplayName("DASH-04 tudo acima de 365 dias é pedido em janelas de até 365 dias, sem lacuna nem sobra")
    void splitsLongRanges() throws Exception {
        wakatime.startDate = "2024-12-01";
        wakatime.days.put(LocalDate.parse("2024-12-01"), day(10, ""));
        wakatime.days.put(TODAY, day(5, ""));

        api().perform(get("/api/wakatime").param("range", "all_time"))
                .andExpect(jsonPath("$.overview.totalDays").value(751))
                .andExpect(jsonPath("$.overview.totalSeconds").value(15));

        assertEquals(List.of(
                "/api/v1/users/current/summaries?start=2024-12-01&end=2025-11-30",
                "/api/v1/users/current/summaries?start=2025-12-01&end=2026-11-30",
                "/api/v1/users/current/summaries?start=2026-12-01&end=2026-12-21"), wakatime.summaryRequests());
    }

    @Test
    @DisplayName("DASH-04 um ano é uma única janela de 365 dias")
    void asksOneYearInOneWindow() throws Exception {
        api().perform(get("/api/wakatime").param("range", "last_year"))
                .andExpect(jsonPath("$.overview.totalDays").value(365));
        assertEquals(List.of("/api/v1/users/current/summaries?start=2025-12-22&end=2026-12-21"),
                wakatime.summaryRequests());
    }

    @Test
    @DisplayName("DASH-08 sem chave e sem snapshot responde 502 sem corpo e não chama a WakaTime")
    void answers502WithoutKey() throws Exception {
        api("", "").perform(get("/api/wakatime"))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(""));
        assertTrue(wakatime.requests.isEmpty());
    }

    @Test
    @DisplayName("DASH-10 projeto ocultado hoje continua sem nome e somado no item isPrivate")
    void keepsHidingPrivateProjects() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "Client-Secret-App", 300, "portfolio", 100)));

        api("waka_test", " secret ").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects[0].name").value("portfolio"))
                .andExpect(jsonPath("$.projects[1].isPrivate").value(true))
                .andExpect(jsonPath("$.projects[1].name").isEmpty())
                .andExpect(jsonPath("$.projects[1].totalSeconds").value(300))
                .andExpect(jsonPath("$.overview.topProject.name").value("portfolio"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsStringIgnoringCase("secret"))));
    }

    @Test
    @DisplayName("DASH-12 o cache segue valendo e, vencido com a WakaTime fora, o último dado é servido")
    void keepsCacheAndLastData() throws Exception {
        wakatime.days.put(TODAY, day(60, ""));
        MockMvc api = api();
        api.perform(get("/api/wakatime")).andExpect(status().isOk());
        int calls = wakatime.requests.size();

        api.perform(get("/api/wakatime")).andExpect(jsonPath("$.overview.totalSeconds").value(60));
        assertEquals(calls, wakatime.requests.size());

        clock.now = clock.now.plusSeconds(181 * 60);
        wakatime.failing = true;
        api.perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.overview.totalSeconds").value(60))
                .andExpect(jsonPath("$.updatedAt").value("2026-12-22T01:00:00Z"));
        assertTrue(wakatime.requests.size() > calls);
    }

    private static final class MovableClock extends Clock {
        Instant now;

        MovableClock(Instant now) {
            this.now = now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(now, zone);
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
