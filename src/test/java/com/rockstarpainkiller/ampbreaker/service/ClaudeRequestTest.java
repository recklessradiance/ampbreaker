package com.rockstarpainkiller.ampbreaker.service;

import com.rockstarpainkiller.ampbreaker.model.SurvivalGuide;
import com.rockstarpainkiller.ampbreaker.model.SurvivalRequest;
import com.anthropic.models.beta.messages.StructuredMessageCreateParams;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClaudeRequestTest {

    @Test
    void requestUsesClaudeWithAGuideSchema() {
        AdhrustadevathaService service = new AdhrustadevathaService("", "claude-opus-5-6");
        SurvivalRequest r = new SurvivalRequest();
        r.setScenario("Flood");
        r.setInventory(List.of("rope"));
        StructuredMessageCreateParams<SurvivalGuide> params = service.buildParams(r, r.getInventory(), "Tenglish");
        String body = params.rawParams()._body().toString();
        assertTrue(body.contains("claude-opus-5-6"));
        assertTrue(body.contains("survivalRateMultiplier"));
        assertTrue(body.contains("Tenglish"));
        assertTrue(body.contains("unknown")); // missing location
    }
}
