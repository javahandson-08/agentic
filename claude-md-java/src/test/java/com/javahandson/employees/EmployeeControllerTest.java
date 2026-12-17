package com.javahandson.employees;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService service;

    @Test
    void giveRaiseReturnsEmployeeWithNewSalary() throws Exception {
        Employee raised = new Employee("E1", "Asha", "Engineering", new BigDecimal("55000.50"), true);
        given(service.giveRaise("E1", 10)).willReturn(raised);

        mockMvc.perform(post("/employees/E1/raise").param("percent", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("E1"))
                .andExpect(jsonPath("$.salary").value(55000.50));
    }

    @Test
    void giveRaiseReturns400ForInvalidPercent() throws Exception {
        given(service.giveRaise("E1", 50))
                .willThrow(new IllegalArgumentException("Raise must be between 1 and 20 percent"));

        mockMvc.perform(post("/employees/E1/raise").param("percent", "50"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Raise must be between 1 and 20 percent"));
    }

    @Test
    void giveRaiseReturns400WhenPercentIsNotANumber() throws Exception {
        mockMvc.perform(post("/employees/E1/raise").param("percent", "ten"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
