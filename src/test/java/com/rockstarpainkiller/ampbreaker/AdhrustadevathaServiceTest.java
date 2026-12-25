package com.rockstarpainkiller.ampbreaker;

import com.rockstarpainkiller.ampbreaker.model.SurvivalGuide;
import com.rockstarpainkiller.ampbreaker.model.SurvivalRequest;
import com.rockstarpainkiller.ampbreaker.service.AdhrustadevathaService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdhrustadevathaServiceTest {

    private static SurvivalRequest request() {
        SurvivalRequest r = new SurvivalRequest();
        r.setScenario("Zombie apocalypse");
        r.setLocation("Hyderabad");
        r.setInventory(List.of("umbrella", "biryani"));
        return r;
    }

    @Test
    void withoutApiKeyReturnsOfflineGuideInEachLanguage() {
        AdhrustadevathaService service = new AdhrustadevathaService("", "m1", "http://127.0.0.1:1");
        for (String lang : new String[]{"English", "Tenglish", "Hinglish", null}) {
            SurvivalGuide guide = service.generateSurvivalGuide(request(), "cloud", null, null, lang);
            assertTrue(guide.getScenarioName().startsWith("[OFFLINE]"));
            assertEquals(5, guide.getSteps().size());
        }
    }

    @Test
    void offlineGuideHandlesMissingInventory() {
        AdhrustadevathaService service = new AdhrustadevathaService("", "m1", "http://127.0.0.1:1");
        SurvivalRequest r = request();
        r.setInventory(null);
        SurvivalGuide guide = service.generateSurvivalGuide(r, null, null, null, "English");
        assertTrue(guide.getSteps().get(1).getDescription().contains("your bare hands"));
    }
}
