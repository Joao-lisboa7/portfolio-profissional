package br.com.joaolisboa.portfolio_profissional.wakatime;

import br.com.joaolisboa.portfolio_profissional.wakatime.client.RestWakatimeClient;
import br.com.joaolisboa.portfolio_profissional.wakatime.controller.WakatimeController;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.Range;
import br.com.joaolisboa.portfolio_profissional.wakatime.dto.StatisticsResponse;
import br.com.joaolisboa.portfolio_profissional.wakatime.service.WakatimeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Function;

import static br.com.joaolisboa.portfolio_profissional.wakatime.FakeWakatime.day;
import static br.com.joaolisboa.portfolio_profissional.wakatime.FakeWakatime.list;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(OutputCaptureExtension.class)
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

    private WakatimeService service() {
        return service("waka_test", "portfolio, api");
    }

    private WakatimeService service(String key, String publicProjects) {
        return new WakatimeService(new RestWakatimeClient(wakatime.url(), key), 180, 720, publicProjects, clock);
    }

    private MockMvc api(String key, String publicProjects) {
        var service = service(key, publicProjects);
        return MockMvcBuilders.standaloneSetup(new WakatimeController(service)).build();
    }

    private MockMvc api() {
        return api("waka_test", "portfolio, api");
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
                .andExpect(jsonPath("$.daily.length()").value(30))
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

        api("waka_test", "p1,p2,p3,p4,p5,p6,p7,p8,p9").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects.length()").value(8))
                .andExpect(jsonPath("$.projects[5].name").value("p6"))
                .andExpect(jsonPath("$.projects[6].isOther").value(true))
                .andExpect(jsonPath("$.projects[7].isPrivate").value(true));
    }

    @Test
    @DisplayName("DASH-34 sem privado, os autorizados que não cabem somam no item isOther, o 8º")
    void sumsOverflowWithoutPrivate() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "p1", 10, "p2", 9, "p3", 8, "p4", 7, "p5", 6,
                "p6", 5, "p7", 4, "p8", 3, "p9", 2)));

        api("waka_test", "p1,p2,p3,p4,p5,p6,p7,p8,p9").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects.length()").value(8))
                .andExpect(jsonPath("$.projects[6].name").value("p7"))
                .andExpect(jsonPath("$.projects[6].isOther").value(false))
                .andExpect(jsonPath("$.projects[7].name").value(nullValue()))
                .andExpect(jsonPath("$.projects[7].isOther").value(true))
                .andExpect(jsonPath("$.projects[7].isPrivate").value(false))
                .andExpect(jsonPath("$.projects[7].totalSeconds").value(5))
                .andExpect(jsonPath("$.projects[7].percent").value(5 * 100.0 / 54))
                .andExpect(jsonPath("$.overview.topProject.name").value("p1"));
    }

    @Test
    @DisplayName("DASH-34 com privado, isOther vem antes dele e segundos e percentuais fecham com o total")
    void sumsOverflowBeforePrivate() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "p1", 10.4, "p2", 9.4, "p3", 8.4, "p4", 7.4,
                "p5", 6.4, "p6", 5.4, "p7", 4.4, "p8", 3.4, "secret", 100.4)));

        var projects = service("waka_test", "p1,p2,p3,p4,p5,p6,p7,p8").statistics(Range.LAST_30_DAYS).projects();

        assertEquals(8, projects.size());
        assertTrue(projects.get(6).isOther() && !projects.get(6).isPrivate() && projects.get(6).name() == null);
        assertTrue(projects.get(7).isPrivate() && !projects.get(7).isOther());
        // p7 e p8 somam 7,8 s
        assertEquals(8, projects.get(6).totalSeconds(), 1);
        assertEquals(156, projects.stream().mapToLong(StatisticsResponse.Project::totalSeconds).sum());
        assertEquals(100.0, projects.stream().mapToDouble(StatisticsResponse.Project::percent).sum(), 1e-9);
    }

    @Test
    @DisplayName("DASH-34 quando os 8 itens cabem não há item isOther, com e sem privado")
    void noOverflowItemWhenEverythingFits() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "p1", 10, "p2", 9, "p3", 8, "p4", 7, "p5", 6,
                "p6", 5, "p7", 4, "p8", 3)));

        for (String allowed : List.of("p1,p2,p3,p4,p5,p6,p7,p8", "p1,p2,p3,p4,p5,p6,p7")) {
            var projects = service("waka_test", allowed).statistics(Range.LAST_30_DAYS).projects();
            assertEquals(8, projects.size(), allowed);
            assertTrue(projects.stream().noneMatch(StatisticsResponse.Project::isOther), allowed);
        }
    }

    @Test
    @DisplayName("DASH-34 o topProject é um projeto autorizado mesmo quando o item isOther é maior que ele")
    void topProjectIsNeverTheOtherItem() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "p1", 10, "p2", 10, "p3", 10, "p4", 10, "p5", 10,
                "p6", 10, "p7", 10, "p8", 10, "p9", 10, "p10", 10)));

        api("waka_test", "p1,p2,p3,p4,p5,p6,p7,p8,p9,p10").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects[7].isOther").value(true))
                .andExpect(jsonPath("$.projects[7].totalSeconds").value(30))
                .andExpect(jsonPath("$.overview.topProject.name").value("p1"))
                .andExpect(content().string(containsString("\"isOther\":true")));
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
    @DisplayName("DASH-05 pedidos simultâneos de um período sem cache buscam na WakaTime uma única vez")
    void fetchesOnceForConcurrentClients() throws Exception {
        wakatime.delayMillis = 300;
        wakatime.days.put(TODAY, day(60, ""));

        for (var response : concurrently(service(), 8)) {
            assertEquals(60, response.get().overview().totalSeconds());
        }

        assertEquals(3, wakatime.requests.size(), wakatime.requests.toString());
    }

    @Test
    @DisplayName("DASH-05 quem esperava uma busca que falhou não repete a chamada")
    void waitersDoNotRefetchAfterFailure() throws Exception {
        wakatime.delayMillis = 300;
        wakatime.failing = true;

        for (var response : concurrently(service(), 8)) {
            assertThrows(ExecutionException.class, response::get);
        }

        assertEquals(1, wakatime.requests.size(), wakatime.requests.toString());
    }

    @Test
    @DisplayName("DASH-06 status diferente de 200, inclusive 202, descarta a busca inteira")
    void rejectsNon200() throws Exception {
        for (String endpoint : List.of("all_time_since_today", "summaries")) {
            for (int code : new int[] {202, 402, 500}) {
                wakatime.override = r -> r.contains(endpoint) ? new FakeWakatime.Reply(code, null) : null;
                assertNothingServed("last_30_days");
            }
        }
    }

    @Test
    @DisplayName("DASH-06 corpo sem data descarta a busca inteira")
    void rejectsBodyWithoutData() throws Exception {
        for (String endpoint : List.of("all_time_since_today", "summaries")) {
            wakatime.override = r -> r.contains(endpoint) ? new FakeWakatime.Reply(200, "{}") : null;
            assertNothingServed("last_30_days");
        }
    }

    @Test
    @DisplayName("DASH-06 menos ou mais dias que o pedido descartam a busca inteira")
    void rejectsWrongDayCount() throws Exception {
        String one = "{\"range\":{\"date\":\"2026-12-21\"},\"grand_total\":{\"total_seconds\":1}}";
        for (int count : new int[] {0, 29, 31}) {
            String body = "{\"data\":[" + String.join(",", Collections.nCopies(count, one)) + "]}";
            wakatime.override = r -> r.contains("summaries") ? new FakeWakatime.Reply(200, body) : null;
            assertNothingServed("last_30_days");
        }
    }

    @Test
    @DisplayName("DASH-06 item sem nome descarta a busca inteira")
    void rejectsNamelessItem() throws Exception {
        for (String field : List.of("languages", "projects", "editors", "operating_systems", "dependencies",
                "categories")) {
            for (String item : List.of("{\"total_seconds\":1}", "{\"name\":\" \",\"total_seconds\":1}")) {
                wakatime.days.put(TODAY, day(1, "\"" + field + "\":[" + item + "]"));
                assertNothingServed("last_30_days");
            }
        }
    }

    @Test
    @DisplayName("DASH-06 uma janela que falha não deixa as outras virarem total parcial")
    void rejectsPartialWindows() throws Exception {
        wakatime.startDate = "2024-12-01";
        wakatime.override = r -> r.contains("start=2025-12-01") ? new FakeWakatime.Reply(500, null) : null;

        assertNothingServed("all_time");
    }

    @Test
    @DisplayName("DASH-07 falha com snapshot anterior serve o último dado com isStale e o updatedAt original")
    void servesStaleSnapshot() throws Exception {
        wakatime.days.put(TODAY, day(60, ""));
        MockMvc api = api();
        api.perform(get("/api/wakatime")).andExpect(jsonPath("$.isStale").value(false));

        clock.now = clock.now.plusSeconds(181 * 60);
        wakatime.failing = true;
        for (int i = 0; i < 2; i++) {
            api.perform(get("/api/wakatime"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isStale").value(true))
                    .andExpect(jsonPath("$.overview.totalSeconds").value(60))
                    .andExpect(jsonPath("$.updatedAt").value("2026-12-22T01:00:00Z"));
        }
    }

    @Test
    @DisplayName("DASH-07 depois de uma falha, 60 s sem nova chamada; depois busca de novo e deixa de ser stale")
    void waitsBeforeRetryingWithSnapshot() throws Exception {
        MockMvc api = api();
        api.perform(get("/api/wakatime"));
        clock.now = clock.now.plusSeconds(181 * 60);
        wakatime.failing = true;
        api.perform(get("/api/wakatime"));
        wakatime.failing = false;
        int calls = wakatime.requests.size();

        clock.now = clock.now.plusSeconds(59);
        api.perform(get("/api/wakatime")).andExpect(jsonPath("$.isStale").value(true));
        assertEquals(calls, wakatime.requests.size());

        clock.now = clock.now.plusSeconds(1);
        api.perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.isStale").value(false))
                .andExpect(jsonPath("$.updatedAt").value(clock.now.toString()));
        assertTrue(wakatime.requests.size() > calls);
    }

    @Test
    @DisplayName("DASH-08 falha sem snapshot responde 502 sem corpo e espera 60 s só naquele período")
    void answers502OnFailureWithoutSnapshot() throws Exception {
        MockMvc api = api();
        wakatime.failing = true;
        api.perform(get("/api/wakatime")).andExpect(status().isBadGateway()).andExpect(content().string(""));
        wakatime.failing = false;
        int calls = wakatime.requests.size();

        clock.now = clock.now.plusSeconds(59);
        api.perform(get("/api/wakatime")).andExpect(status().isBadGateway()).andExpect(content().string(""));
        assertEquals(calls, wakatime.requests.size());
        api.perform(get("/api/wakatime").param("range", "last_year")).andExpect(status().isOk());

        clock.now = clock.now.plusSeconds(1);
        api.perform(get("/api/wakatime")).andExpect(status().isOk()).andExpect(jsonPath("$.isStale").value(false));
    }

    @Test
    @DisplayName("DASH-09 só publica nome igual a um da lista, sem diferenciar maiúsculas e com a lista aparada")
    void publishesOnlyAllowedNames() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects",
                "Portfolio", 100, "portfolio-client", 500, "port", 400, "API", 50)));

        api("waka_test", "  PORTFOLIO , api ,, ").perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects.length()").value(3))
                .andExpect(jsonPath("$.projects[0].name").value("Portfolio"))
                .andExpect(jsonPath("$.projects[1].name").value("API"))
                .andExpect(jsonPath("$.overview.topProject.name").value("Portfolio"))
                .andExpect(content().string(not(containsString("portfolio-client"))))
                .andExpect(content().string(not(containsString("\"port\""))));
    }

    @Test
    @DisplayName("DASH-09 lista vazia não publica nenhum nome em nenhum período")
    void emptyListPublishesNothing() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "alpha-app", 100, "beta-app", 50)));
        for (String allowed : List.of("", " , ")) {
            MockMvc api = api("waka_test", allowed);
            for (String range : List.of("last_30_days", "last_year", "all_time")) {
                api.perform(get("/api/wakatime").param("range", range))
                        .andExpect(jsonPath("$.projects.length()").value(1))
                        .andExpect(jsonPath("$.projects[0].isPrivate").value(true))
                        .andExpect(jsonPath("$.overview.topProject").isEmpty())
                        .andExpect(content().string(not(containsString("-app"))));
            }
        }
    }

    @Test
    @DisplayName("DASH-09 o Spring lê WAKATIME_PUBLIC_PROJECTS e ignora WAKATIME_PRIVATE_PROJECTS")
    void readsOnlyThePublicList() {
        LocalDate today = LocalDate.now(ZoneId.of(wakatime.timezone));
        wakatime.days.put(today, day(0, list("projects", "alpha-app", 100, "beta-app", 50)));
        for (var properties : List.of(
                Map.<String, Object>of("WAKATIME_PUBLIC_PROJECTS", "beta-app", "WAKATIME_PRIVATE_PROJECTS", "beta"),
                Map.<String, Object>of("WAKATIME_PRIVATE_PROJECTS", "beta"))) {
            try (var context = new AnnotationConfigApplicationContext()) {
                var all = new HashMap<>(properties);
                all.put("wakatime.api.base-url", wakatime.url());
                all.put("wakatime.api.key", "waka_test");
                context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", all));
                context.register(RestWakatimeClient.class, WakatimeService.class);
                context.refresh();

                var names = context.getBean(WakatimeService.class).statistics(Range.LAST_30_DAYS).projects()
                        .stream().map(StatisticsResponse.Project::name).filter(Objects::nonNull).toList();

                assertEquals(properties.containsKey("WAKATIME_PUBLIC_PROJECTS") ? List.of("beta-app") : List.of(),
                        names);
            }
        }
    }

    @Test
    @DisplayName("DASH-10 os demais projetos somam tempo e percentual num item isPrivate, sem nome nem rótulo")
    void groupsEveryOtherProject() throws Exception {
        wakatime.days.put(TODAY, day(0, list("projects", "portfolio", 100, "client-a", 200)));
        wakatime.days.put(TODAY.minusDays(1), day(0, list("projects", "client-b", 100)));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.projects.length()").value(2))
                .andExpect(jsonPath("$.projects[1].isPrivate").value(true))
                .andExpect(jsonPath("$.projects[1].private").doesNotExist())
                .andExpect(jsonPath("$.projects[1].name").value(nullValue()))
                .andExpect(jsonPath("$.projects[1].totalSeconds").value(300))
                .andExpect(jsonPath("$.projects[1].percent").value(75.0))
                .andExpect(content().string(containsString("\"isPrivate\":true")))
                .andExpect(content().string(not(containsString("client"))))
                .andExpect(content().string(not(containsStringIgnoringCase("privad"))));
    }

    @Test
    @DisplayName("DASH-13 status diferente de ok, is_up_to_date false ou 202 marcam isSyncing")
    void marksSyncing() throws Exception {
        for (var reply : List.of(
                new FakeWakatime.Reply(200, "{\"data\":{\"status\":\"pending_update\",\"is_up_to_date\":true}}"),
                new FakeWakatime.Reply(200, "{\"data\":{\"status\":\"ok\",\"is_up_to_date\":false}}"),
                new FakeWakatime.Reply(202, null),
                new FakeWakatime.Reply(202, ""))) {
            wakatime.override = r -> r.contains("/stats/") ? reply : null;
            api().perform(get("/api/wakatime").param("range", "last_year"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.isSyncing").value(true));
        }
        assertTrue(wakatime.requests.contains("/api/v1/users/current/stats/last_year"), wakatime.requests.toString());
    }

    @Test
    @DisplayName("DASH-13 status ok e atualizado não marca isSyncing em nenhum período")
    void notSyncingWhenUpToDate() throws Exception {
        MockMvc api = api();
        for (String range : List.of("last_30_days", "last_year", "all_time")) {
            api.perform(get("/api/wakatime").param("range", range))
                    .andExpect(jsonPath("$.isSyncing").value(false));
            assertTrue(wakatime.requests.contains("/api/v1/users/current/stats/" + range));
        }
    }

    @Test
    @DisplayName("DASH-13 falha na chamada de sincronização não derruba os números nem marca isSyncing")
    void syncFailureIsNotFatal(CapturedOutput output) throws Exception {
        wakatime.days.put(TODAY, day(60, ""));
        for (var reply : List.of(
                new FakeWakatime.Reply(402, "{\"error\":\"waka_test corpo-secreto\"}"),
                new FakeWakatime.Reply(500, "{\"error\":\"waka_test corpo-secreto\"}"),
                new FakeWakatime.Reply(200, "nao-json waka_test corpo-secreto"),
                new FakeWakatime.Reply(200, "{}"))) {
            wakatime.override = r -> r.contains("/stats/") ? reply : null;
            api().perform(get("/api/wakatime"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.overview.totalSeconds").value(60))
                    .andExpect(jsonPath("$.isSyncing").value(false));
        }
        assertTrue(output.getAll().contains("sincronização"));
        assertFalse(output.getAll().contains("waka_test"));
        assertFalse(output.getAll().contains("corpo-secreto"));
    }

    @Test
    @DisplayName("DASH-14 um ponto por dia do calendário, em ordem, com coding, IA e o resto")
    void sendsDailyPoints() throws Exception {
        wakatime.days.put(TODAY, day(100, list("categories", "Coding", 60, "AI Coding", 30, "Debugging", 10)));
        wakatime.days.put(TODAY.minusDays(29), day(50, list("categories", "Coding", 40, "AI Coding", 20)));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.daily.length()").value(30))
                .andExpect(jsonPath("$.daily[0].date").value("2026-11-22"))
                .andExpect(jsonPath("$.daily[0].totalSeconds").value(50))
                .andExpect(jsonPath("$.daily[0].otherSeconds").value(0))
                .andExpect(jsonPath("$.daily[1].date").value("2026-11-23"))
                .andExpect(jsonPath("$.daily[1].totalSeconds").value(0))
                .andExpect(jsonPath("$.daily[29].date").value("2026-12-21"))
                .andExpect(jsonPath("$.daily[29].codingSeconds").value(60))
                .andExpect(jsonPath("$.daily[29].aiCodingSeconds").value(30))
                .andExpect(jsonPath("$.daily[29].otherSeconds").value(10));
    }

    @Test
    @DisplayName("DASH-14 os pontos saem ordenados por data mesmo se a WakaTime devolver fora de ordem")
    void sortsDailyPoints() throws Exception {
        List<String> items = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            items.add("{\"range\":{\"date\":\"" + TODAY.minusDays(i) + "\"},\"grand_total\":{\"total_seconds\":"
                    + (i == 0 ? 0 : 1) + "}}");
        }
        String body = "{\"data\":[" + String.join(",", items) + "]}";
        wakatime.override = r -> r.contains("summaries") ? new FakeWakatime.Reply(200, body) : null;

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.daily[0].date").value("2026-11-22"))
                .andExpect(jsonPath("$.daily[29].date").value("2026-12-21"))
                .andExpect(jsonPath("$.overview.currentStreak").value(29));
    }

    @Test
    @DisplayName("DASH-14 janela do heatmap: 1 ano inteiro; em tudo, só os últimos 365 dias")
    void limitsHeatmapWindow() throws Exception {
        wakatime.startDate = "2024-12-01";
        for (String range : List.of("last_year", "all_time")) {
            api().perform(get("/api/wakatime").param("range", range))
                    .andExpect(jsonPath("$.daily.length()").value(365))
                    .andExpect(jsonPath("$.daily[0].date").value("2025-12-22"))
                    .andExpect(jsonPath("$.daily[364].date").value("2026-12-21"));
        }
    }

    @Test
    @DisplayName("DASH-14 em tudo não há ponto anterior ao primeiro dia com dados")
    void doesNotInventDaysBeforeStart() throws Exception {
        api().perform(get("/api/wakatime").param("range", "all_time"))
                .andExpect(jsonPath("$.daily.length()").value(249))
                .andExpect(jsonPath("$.daily[0].date").value("2026-04-17"));
    }

    @Test
    @DisplayName("DASH-15 last_year e all_time trazem um ponto por mês, em ordem, com todos os dias do período")
    void sendsMonthlyPoints() throws Exception {
        wakatime.startDate = "2024-12-01";
        wakatime.days.put(LocalDate.parse("2024-12-05"), day(10, list("categories", "Coding", 10)));
        wakatime.days.put(TODAY, day(100, list("categories", "Coding", 60, "AI Coding", 30)));
        wakatime.days.put(TODAY.minusDays(1), day(100, list("categories", "AI Coding", 100)));

        api().perform(get("/api/wakatime").param("range", "all_time"))
                .andExpect(jsonPath("$.monthly.length()").value(25))
                .andExpect(jsonPath("$.monthly[0].month").value("2024-12"))
                .andExpect(jsonPath("$.monthly[0].totalSeconds").value(10))
                .andExpect(jsonPath("$.monthly[1].month").value("2025-01"))
                .andExpect(jsonPath("$.monthly[24].month").value("2026-12"))
                .andExpect(jsonPath("$.monthly[24].totalSeconds").value(200))
                .andExpect(jsonPath("$.monthly[24].codingSeconds").value(60))
                .andExpect(jsonPath("$.monthly[24].aiCodingSeconds").value(130))
                .andExpect(jsonPath("$.monthly[24].otherSeconds").value(10));
        api().perform(get("/api/wakatime").param("range", "last_year"))
                .andExpect(jsonPath("$.monthly.length()").value(13))
                .andExpect(jsonPath("$.monthly[0].month").value("2025-12"));
    }

    @Test
    @DisplayName("DASH-15 last_30_days não traz pontos mensais")
    void noMonthlyFor30Days() throws Exception {
        wakatime.days.put(TODAY, day(100, ""));
        api().perform(get("/api/wakatime")).andExpect(jsonPath("$.monthly").isEmpty());
    }

    @Test
    @DisplayName("DASH-02 as somas diária e mensal fecham com o total, mesmo com segundos fracionados")
    void seriesAddUpToTheTotal() throws Exception {
        for (int i = 0; i < 90; i++) {
            wakatime.days.put(TODAY.minusDays(i), day(10.4, ""));
        }
        var year = service().statistics(Range.LAST_YEAR);
        var month = service().statistics(Range.LAST_30_DAYS);

        assertEquals(936, year.overview().totalSeconds());
        assertEquals(936, year.daily().stream().mapToLong(StatisticsResponse.DailyPoint::totalSeconds).sum());
        assertEquals(936, year.monthly().stream().mapToLong(StatisticsResponse.MonthlyPoint::totalSeconds).sum());
        assertEquals(312, month.overview().totalSeconds());
        assertEquals(312, month.daily().stream().mapToLong(StatisticsResponse.DailyPoint::totalSeconds).sum());
    }

    @Test
    @DisplayName("DASH-16 dias ativos, total de dias, sequência atual e maior sequência")
    void computesStreaks() throws Exception {
        for (int ago : new int[] {0, 1, 2, 10, 11, 12, 13, 14, 20}) {
            wakatime.days.put(TODAY.minusDays(ago), day(60, ""));
        }
        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.overview.activeDays").value(9))
                .andExpect(jsonPath("$.overview.totalDays").value(30))
                .andExpect(jsonPath("$.overview.currentStreak").value(3))
                .andExpect(jsonPath("$.overview.longestStreak").value(5));
    }

    @Test
    @DisplayName("DASH-16 hoje zerado não quebra a sequência; ontem zerado quebra")
    void currentStreakToleratesAnEmptyToday() throws Exception {
        wakatime.days.put(TODAY.minusDays(1), day(60, ""));
        wakatime.days.put(TODAY.minusDays(2), day(60, ""));
        assertEquals(2, service().statistics(Range.LAST_30_DAYS).overview().currentStreak());

        wakatime.days.remove(TODAY.minusDays(1));
        var overview = service().statistics(Range.LAST_30_DAYS).overview();
        assertEquals(0, overview.currentStreak());
        assertEquals(1, overview.longestStreak());
    }

    @Test
    @DisplayName("DASH-16 as sequências usam todos os dias do período, além da janela do heatmap")
    void streaksUseTheWholeRange() throws Exception {
        wakatime.startDate = "2024-12-01";
        for (int i = 0; i < 400; i++) {
            wakatime.days.put(TODAY.minusDays(i), day(60, ""));
        }
        api().perform(get("/api/wakatime").param("range", "all_time"))
                .andExpect(jsonPath("$.overview.activeDays").value(400))
                .andExpect(jsonPath("$.overview.totalDays").value(751))
                .andExpect(jsonPath("$.overview.currentStreak").value(400))
                .andExpect(jsonPath("$.overview.longestStreak").value(400));
    }

    private static String editor(String name, int seconds, int ai, int human) {
        return "{\"name\":\"" + name + "\",\"total_seconds\":" + seconds
                + ",\"ai_additions\":" + ai + ",\"human_additions\":" + human + "}";
    }

    private static String editors(String... items) {
        return "\"editors\":[" + String.join(",", items) + "]";
    }

    private static String dependencies(String... names) {
        Object[] pairs = new Object[names.length * 2];
        for (int i = 0; i < names.length; i++) {
            pairs[2 * i] = names[i];
            pairs[2 * i + 1] = 1;
        }
        return list("dependencies", pairs);
    }

    @Test
    @DisplayName("DASH-20 (API) linhas de IA e humanas somadas dos editores, com participação e dias com IA")
    void sumsAiLines() throws Exception {
        wakatime.days.put(TODAY, day(100, editors(editor("Claude Code", 60, 200, 0), editor("VS Code", 40, 10, 90))));
        wakatime.days.put(TODAY.minusDays(1), day(100, editors(editor("VS Code", 100, 0, 100))));
        wakatime.days.put(TODAY.minusDays(2), day(100, list("categories", "AI Coding", 30)));
        wakatime.days.put(TODAY.minusDays(3), day(0, editors(editor("Claude Code", 0, 100, 0))));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.ai.hasAiData").value(true))
                .andExpect(jsonPath("$.ai.aiAdditions").value(310))
                .andExpect(jsonPath("$.ai.humanAdditions").value(190))
                .andExpect(jsonPath("$.ai.aiSharePercent").value(62.0))
                .andExpect(jsonPath("$.ai.aiActiveDays").value(3));
    }

    @Test
    @DisplayName("DASH-21 (API) sem linhas a participação é null, mesmo com tempo de AI Coding")
    void noShareWithoutLines() throws Exception {
        wakatime.days.put(TODAY, day(100, editors(editor("VS Code", 100, 0, 0))
                + "," + list("categories", "AI Coding", 30)));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.ai.hasAiData").value(false))
                .andExpect(jsonPath("$.ai.aiSharePercent").value(nullValue()))
                .andExpect(jsonPath("$.ai.aiActiveDays").value(1))
                .andExpect(jsonPath("$.ai.tools").isEmpty());
    }

    @Test
    @DisplayName("DASH-22 só editores com linhas de IA, do maior para o menor, com percentual sobre essas linhas")
    void listsOnlyAiTools() throws Exception {
        wakatime.days.put(TODAY, day(100, editors(
                editor("Cursor", 10, 30, 0), editor("VS Code", 90, 0, 500), editor("Claude Code", 0, 50, 0))));
        wakatime.days.put(TODAY.minusDays(1), day(100, editors(editor("Claude Code", 5, 20, 5))));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.ai.tools.length()").value(2))
                .andExpect(jsonPath("$.ai.tools[0].name").value("Claude Code"))
                .andExpect(jsonPath("$.ai.tools[0].aiAdditions").value(70))
                .andExpect(jsonPath("$.ai.tools[0].percent").value(70.0))
                .andExpect(jsonPath("$.ai.tools[1].name").value("Cursor"))
                .andExpect(jsonPath("$.ai.tools[1].percent").value(30.0));
    }

    private void seenOnDays(int count, String... names) {
        for (int ago = 0; ago < count; ago++) {
            wakatime.days.put(TODAY.minusDays(ago), day(1, dependencies(names)));
        }
    }

    @Test
    @DisplayName("DASH-23 agrupa dependências por tecnologia e conta dias distintos, do maior para o menor")
    void ranksFrameworksByDays() throws Exception {
        wakatime.days.put(TODAY, day(1, dependencies("org.springframework.boot.SpringApplication",
                "org.springframework.web.bind.annotation", "react", "br.com.cliente.Segredo")));
        wakatime.days.put(TODAY.minusDays(1), day(1, dependencies("React-DOM/client", "@cliente/interno",
                "org.springframework.data", "org.junit.jupiter.api.Test")));
        wakatime.days.put(TODAY.minusDays(2), day(1, dependencies("react/jsx-runtime", "org.junit.jupiter.api.Test",
                "org.springframework.boot")));
        wakatime.days.put(TODAY.minusDays(3), day(1, dependencies("react", "org.junit.jupiter.api.Test")));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.frameworks.length()").value(3))
                .andExpect(jsonPath("$.frameworks[0].name").value("React"))
                .andExpect(jsonPath("$.frameworks[0].days").value(4))
                .andExpect(jsonPath("$.frameworks[?(@.name == 'Spring')].days").value(3))
                .andExpect(jsonPath("$.frameworks[?(@.name == 'JUnit')].days").value(3))
                .andExpect(content().string(not(containsStringIgnoringCase("cliente"))))
                .andExpect(content().string(not(containsString("org."))));
    }

    @Test
    @DisplayName("DASH-23 next-themes não conta como Next.js, react-icons não conta como React, nem preact ou nextra")
    void lookalikePackagesDoNotCount() throws Exception {
        seenOnDays(3, "next-themes", "react-icons", "react-icons/fa", "preact",
                "nextra", "vite-plugin-svgr", "expressive-code", "flask_cors");

        api().perform(get("/api/wakatime")).andExpect(jsonPath("$.frameworks").isEmpty());
    }

    @Test
    @DisplayName("DASH-23 o catálogo reconhece cada tecnologia prevista no design")
    void recognisesTheCatalog() throws Exception {
        List<String> samples = List.of("org.springframework.boot", "jakarta.persistence.Entity", "org.hibernate",
                "org.junit", "react-dom", "react-router", "@tailwindcss/vite", "vite", "vitest/config",
                "@radix-ui/react-slot", "react-i18next", "pandas", "numpy", "fastapi", "flask", "django", "express",
                "next/link", "@angular/core", "vue");
        for (String sample : samples) {
            seenOnDays(3, sample);
            assertEquals(1, service().statistics(Range.LAST_30_DAYS).frameworks().size(), sample);
        }
        seenOnDays(3, "jakarta.persistence.Entity");
        wakatime.days.put(TODAY.minusDays(1), day(1, dependencies("org.hibernate.Session")));
        var frameworks = service().statistics(Range.LAST_30_DAYS).frameworks();
        assertEquals(List.of(new StatisticsResponse.Framework("JPA/Hibernate", 3)),
                frameworks);
    }

    @Test
    @DisplayName("DASH-23 imports Java sem org., react-router-dom e @vitejs/plugin-react são reconhecidos")
    void recognisesRealNames() throws Exception {
        Map<String, String> samples = Map.of(
                "springframework.web", "Spring", "junit.jupiter", "JUnit",
                "hibernate.annotations", "JPA/Hibernate", "react-router-dom", "React Router",
                "@vitejs/plugin-react", "Vite");
        for (var sample : samples.entrySet()) {
            seenOnDays(3, sample.getKey());
            assertEquals(List.of(new StatisticsResponse.Framework(sample.getValue(), 3)),
                    service().statistics(Range.LAST_30_DAYS).frameworks(), sample.getKey());
        }
    }

    @Test
    @DisplayName("DASH-23 caminhos node_modules/... não contam")
    void nodeModulesPathsDoNotCount() throws Exception {
        seenOnDays(3, "node_modules/react", "node_modules/vite/client",
                "node_modules/@vitejs/plugin-react", "node_modules/react-router-dom");

        api().perform(get("/api/wakatime")).andExpect(jsonPath("$.frameworks").isEmpty());
    }

    @Test
    @DisplayName("DASH-23 no máximo 10 tecnologias, as de mais dias")
    void limitsFrameworks() throws Exception {
        seenOnDays(3, "react", "vue", "django", "flask", "express", "next",
                "pandas", "numpy", "fastapi", "vite", "vitest", "i18next");
        wakatime.days.put(TODAY.minusDays(3), day(1, dependencies("vitest", "i18next")));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.frameworks.length()").value(10))
                .andExpect(jsonPath("$.frameworks[0].days").value(4))
                .andExpect(jsonPath("$.frameworks[1].days").value(4))
                .andExpect(jsonPath("$.frameworks[2].days").value(3));
    }

    @Test
    @DisplayName("DASH-23 tecnologia vista em 2 dias fica fora; em 3 dias distintos, entra")
    void requiresThreeDistinctDays() throws Exception {
        wakatime.days.put(TODAY, day(1, dependencies("vue", "django", "django.db", "django/forms")));
        wakatime.days.put(TODAY.minusDays(10), day(1, dependencies("vue", "django")));
        wakatime.days.put(TODAY.minusDays(20), day(1, dependencies("vue")));

        api().perform(get("/api/wakatime"))
                .andExpect(jsonPath("$.frameworks.length()").value(1))
                .andExpect(jsonPath("$.frameworks[0].name").value("Vue"))
                .andExpect(jsonPath("$.frameworks[0].days").value(3));
    }

    @Test
    @DisplayName("DASH-23 Bean Validation, Mockito e Jackson são reconhecidos")
    void recognisesValidationMockitoAndJackson() throws Exception {
        Map<String, String> samples = Map.of(
                "jakarta.validation.Valid", "Bean Validation",
                "mockito.Mockito", "Mockito", "org.mockito.junit", "Mockito",
                "fasterxml.jackson", "Jackson", "com.fasterxml.jackson.annotation", "Jackson",
                "tools.jackson.databind", "Jackson");
        for (var sample : samples.entrySet()) {
            seenOnDays(3, sample.getKey());
            assertEquals(List.of(new StatisticsResponse.Framework(sample.getValue(), 3)),
                    service().statistics(Range.LAST_30_DAYS).frameworks(), sample.getKey());
        }
    }

    @Test
    @DisplayName("DASH-11 a chave não aparece em corpo, header nem log, em sucesso e em falha")
    void neverExposesTheKey(CapturedOutput output) throws Exception {
        for (String key : List.of("waka_MARCADOR-1234", "waka_sec_MARCADOR-5678")) {
            List<String> secrets = List.of(key, base64(key), base64(key + ":"), "MARCADOR");
            String echo = "{\"error\":\"invalid key " + String.join(" ", secrets) + "\"}";
            wakatime.days.put(TODAY, day(60, ""));
            List<Function<String, FakeWakatime.Reply>> scenarios = List.of(
                    r -> null,
                    r -> r.contains("/stats/") ? new FakeWakatime.Reply(500, echo) : null,
                    r -> new FakeWakatime.Reply(401, echo),
                    r -> new FakeWakatime.Reply(500, echo),
                    r -> new FakeWakatime.Reply(202, echo),
                    r -> new FakeWakatime.Reply(200, echo),
                    r -> new FakeWakatime.Reply(200, "nao-json " + echo),
                    r -> r.contains("summaries")
                            ? new FakeWakatime.Reply(200, "{\"data\":[{\"grand_total\":{\"total_seconds\":\""
                                    + key + "\"}}]}")
                            : null);
            for (var scenario : scenarios) {
                wakatime.override = scenario;
                var response = api(key, "").perform(get("/api/wakatime")).andReturn().getResponse();
                String sent = response.getContentAsString() + response.getHeaderNames().stream()
                        .map(h -> h + ": " + response.getHeaders(h)).toList();
                secrets.forEach(secret -> assertFalse(sent.contains(secret), sent));
            }
            secrets.forEach(secret -> assertFalse(output.getAll().contains(secret), "chave no log: " + secret));
        }
        assertTrue(output.getAll().contains("Falha ao consultar WakaTime"));
    }

    @Test
    @DisplayName("DASH-12 last_30_days é servido do cache até 180 min")
    void cachesThirtyDaysFor180Minutes() throws Exception {
        assertCachedFor("last_30_days", 180);
    }

    @Test
    @DisplayName("DASH-12 last_year e all_time são servidos do cache até 720 min")
    void cachesLongRangesFor720Minutes() throws Exception {
        assertCachedFor("last_year", 720);
        assertCachedFor("all_time", 720);
    }

    private void assertCachedFor(String range, int minutes) throws Exception {
        wakatime.days.put(TODAY, day(60, ""));
        Instant start = clock.now;
        MockMvc api = api();
        api.perform(get("/api/wakatime").param("range", range)).andExpect(status().isOk());
        int calls = wakatime.requests.size();

        clock.now = start.plusSeconds(minutes * 60L - 1);
        api.perform(get("/api/wakatime").param("range", range))
                .andExpect(jsonPath("$.updatedAt").value(start.toString()));
        assertEquals(calls, wakatime.requests.size());

        clock.now = start.plusSeconds(minutes * 60L);
        api.perform(get("/api/wakatime").param("range", range))
                .andExpect(jsonPath("$.updatedAt").value(clock.now.toString()));
        assertTrue(wakatime.requests.size() > calls);
        clock.now = start;
    }

    private static String base64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private void assertNothingServed(String range) throws Exception {
        api().perform(get("/api/wakatime").param("range", range))
                .andExpect(status().isBadGateway())
                .andExpect(content().string(""));
    }

    private static List<Future<StatisticsResponse>> concurrently(WakatimeService service, int clients)
            throws InterruptedException {
        try (var pool = Executors.newFixedThreadPool(clients)) {
            Callable<StatisticsResponse> request = () -> service.statistics(Range.LAST_30_DAYS);
            return pool.invokeAll(Collections.nCopies(clients, request));
        }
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
