package com.rockstarpainkiller.ampbreaker.service;

import com.rockstarpainkiller.ampbreaker.model.SurvivalGuide;
import com.rockstarpainkiller.ampbreaker.model.SurvivalRequest;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GeminiFailoverTest {

    private HttpServer server;
    private final List<String> calls = new CopyOnWriteArrayList<>();

    private static final String GUIDE = "{\\\"scenarioName\\\":\\\"Rain Drama\\\",\\\"threatLevel\\\":\\\"Mild\\\",\\\"steps\\\":[{\\\"title\\\":\\\"Run\\\",\\\"description\\\":\\\"Go. Now.\\\",\\\"survivalRateMultiplier\\\":1.5}],\\\"recommendedGear\\\":\\\"Boat\\\",\\\"humorousQuote\\\":\\\"Wet.\\\"}";

    private String start(int firstModelStatus) throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1beta/models/", ex -> {
            String path = ex.getRequestURI().getPath();
            calls.add(path + " key=" + ex.getRequestHeaders().getFirst("x-goog-api-key") + " query=" + ex.getRequestURI().getQuery());
            byte[] out;
            int status;
            if (path.contains("first")) {
                status = firstModelStatus;
                out = "{\"error\":{\"code\":429}}".getBytes(StandardCharsets.UTF_8);
            } else {
                status = 200;
                out = ("{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"" + GUIDE + "\"}]}}]}").getBytes(StandardCharsets.UTF_8);
            }
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(status, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    private static SurvivalRequest request() {
        SurvivalRequest r = new SurvivalRequest();
        r.setScenario("Flood");
        r.setInventory(List.of("rope"));
        return r;
    }

    @Test
    void movesToTheNextModelWhenTheFreeQuotaRunsOut() throws Exception {
        String url = start(429);
        AdhrustadevathaService service = new AdhrustadevathaService("server-key", "first-model, second-model", url);
        SurvivalGuide guide = service.generateSurvivalGuide(request(), "cloud", null, null, "English");
        assertEquals("Rain Drama", guide.getScenarioName());
        assertEquals(2, calls.size());
        assertTrue(calls.get(0).contains("first-model"));
        assertTrue(calls.get(1).contains("second-model:generateContent key=server-key query=null"), calls.get(1));
    }

    @Test
    void fallsBackToOfflineGuideWhenEveryModelFails() throws Exception {
        String url = start(429);
        AdhrustadevathaService service = new AdhrustadevathaService("server-key", "first-model", url);
        SurvivalGuide guide = service.generateSurvivalGuide(request(), "cloud", null, null, "Tenglish");
        assertTrue(guide.getScenarioName().startsWith("[OFFLINE]"));
    }

    @Test
    void callersOwnKeyIsUsedWhenGiven() throws Exception {
        String url = start(200);
        AdhrustadevathaService service = new AdhrustadevathaService("server-key", "second-model", url);
        service.generateSurvivalGuide(request(), "cloud", "caller-key", null, "English");
        assertTrue(calls.get(0).contains("key=caller-key"));
    }

    @Test
    void parsesJsonWrappedInCodeFences() {
        AdhrustadevathaService service = new AdhrustadevathaService("", "m", "http://127.0.0.1:1");
        String fenced = "```json\n" + GUIDE.replace("\\\"", "\"") + "\n```";
        assertTrue(service.parseGuide(fenced).isPresent());
        assertTrue(service.parseGuide("not json").isEmpty());
    }

    @Test
    void promptTreatsUserTextAsSubjectAndHandlesMissingLocation() {
        AdhrustadevathaService service = new AdhrustadevathaService("", "m", "http://127.0.0.1:1");
        String prompt = service.buildPrompt(request(), List.of("rope"), "Hinglish");
        assertTrue(prompt.contains("Current Location: unknown"));
        assertTrue(prompt.contains("Hinglish"));
    }
}
