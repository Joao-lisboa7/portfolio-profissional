package br.com.joaolisboa.portfolio_profissional.wakatime;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** WakaTime simulada em HTTP local: os testes nunca chamam a API real (AD-006). */
class FakeWakatime implements AutoCloseable {

    private final HttpServer server;
    final List<String> requests = new ArrayList<>();
    String startDate = "2026-04-17";
    String timezone = "America/Sao_Paulo";
    boolean failing = false;
    /** Campos JSON (sem chaves externas) de um dia; os dias ausentes vêm zerados. */
    final Map<LocalDate, String> days = new HashMap<>();

    FakeWakatime() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", this::handle);
        server.start();
    }

    String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/api/v1";
    }

    List<String> summaryRequests() {
        return requests.stream().filter(r -> r.contains("/summaries")).toList();
    }

    static String day(double total, String extra) {
        return "\"grand_total\":{\"total_seconds\":" + total + "}" + (extra.isEmpty() ? "" : "," + extra);
    }

    static String list(String field, Object... namesAndSeconds) {
        StringBuilder json = new StringBuilder("\"" + field + "\":[");
        for (int i = 0; i < namesAndSeconds.length; i += 2) {
            if (i > 0) json.append(',');
            json.append("{\"name\":\"").append(namesAndSeconds[i])
                    .append("\",\"total_seconds\":").append(namesAndSeconds[i + 1]).append('}');
        }
        return json.append(']').toString();
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();
        requests.add(path + (query == null ? "" : "?" + query));
        if (failing) {
            send(exchange, 500, "{\"error\":\"boom\"}");
        } else if (path.endsWith("/all_time_since_today")) {
            send(exchange, 200, "{\"data\":{\"range\":{\"start_date\":\"" + startDate
                    + "\",\"timezone\":\"" + timezone + "\"}}}");
        } else if (path.endsWith("/summaries")) {
            send(exchange, 200, summaries(query));
        } else {
            send(exchange, 404, "{}");
        }
    }

    private String summaries(String query) {
        Map<String, String> params = new HashMap<>();
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            params.put(kv[0], kv[1]);
        }
        LocalDate end = LocalDate.parse(params.get("end"));
        StringBuilder json = new StringBuilder("{\"data\":[");
        for (LocalDate d = LocalDate.parse(params.get("start")); !d.isAfter(end); d = d.plusDays(1)) {
            if (json.charAt(json.length() - 1) != '[') json.append(',');
            json.append("{\"range\":{\"date\":\"").append(d).append("\"},")
                    .append(days.getOrDefault(d, day(0, ""))).append('}');
        }
        return json.append("]}").toString();
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
