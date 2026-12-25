package com.rockstarpainkiller.ampbreaker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"anthropic.api.key=", "ampbreaker.rate-limit.per-minute=3"})
@AutoConfigureMockMvc
class SurvivalControllerTest {

    @Autowired
    private MockMvc mvc;

    private static final String BODY = "{\"scenario\":\"Flood\",\"location\":\"Office\",\"inventory\":[\"laptop\"]}";

    @Test
    void validRequestGetsAGuide() throws Exception {
        mvc.perform(post("/api/survival/generate").contentType(MediaType.APPLICATION_JSON)
                        .header("X-Provider", "cloud").header("X-Language", "English")
                        .header("X-Forwarded-For", "1.1.1.1").content(BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps.length()").value(5))
                .andExpect(jsonPath("$.humorousQuote").isString());
    }

    @Test
    void missingScenarioIsRejected() throws Exception {
        mvc.perform(post("/api/survival/generate").contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-For", "2.2.2.2")
                        .content("{\"location\":\"x\",\"inventory\":[\"a\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tooManyRequestsAreLimited() throws Exception {
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/survival/generate").contentType(MediaType.APPLICATION_JSON)
                    .header("X-Forwarded-For", "3.3.3.3").content(BODY)).andExpect(status().isOk());
        }
        mvc.perform(post("/api/survival/generate").contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", "3.3.3.3").content(BODY)).andExpect(status().isTooManyRequests());
    }
}
