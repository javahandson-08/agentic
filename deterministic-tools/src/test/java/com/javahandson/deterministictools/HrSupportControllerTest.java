package com.javahandson.deterministictools;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Starts the whole app with the fake model. The question goes through ChatClient,
 * the fake model asks for a tool, and Spring AI runs the real @Tool method.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("fake")
class HrSupportControllerTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-11-29T06:30:00Z"), ZoneId.of("Asia/Kolkata"));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void managerGetsTheExactBonusFromTheTool() throws Exception {
        ask("MGR-7", "How much bonus will EMP-1029 get this year?")
                .andExpect(content().string(containsString("\"bonus\":149900.00")))
                .andExpect(content().string(containsString("\"monthsOfService\":17")));
    }

    @Test
    void anotherTeamsEmployeeIsNotFound() throws Exception {
        ask("MGR-9", "How much bonus will EMP-1029 get this year?")
                .andExpect(content().string(containsString("No employee EMP-1029 found in your team")));
    }

    @Test
    void leaveQuestionUsesTheEnumTool() throws Exception {
        ask("MGR-7", "How many days of sick leave do we get?")
                .andExpect(content().string(containsString("\"daysPerYear\":10")));
    }

    private org.springframework.test.web.servlet.ResultActions ask(String managerId, String question)
            throws Exception {
        return mockMvc.perform(post("/hr/ask")
                        .header("X-Manager-Id", managerId)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(question))
                .andExpect(status().isOk());
    }
}
