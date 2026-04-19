package org.sv.smallestmultiple;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SmallestMultipleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void defaultMaxDivisor_returnsRange1To25() throws Exception {
        mockMvc.perform(get("/smallest-multiple"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(1))
                .andExpect(jsonPath("$.to").value(25))
                .andExpect(jsonPath("$.result").value(26771144400L));
    }

    @Test
    void maxDivisor_10_returnsCorrectResult() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("maxDivisor", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(1))
                .andExpect(jsonPath("$.to").value(10))
                .andExpect(jsonPath("$.result").value(2520));
    }

    @Test
    void maxDivisor_1_returnsRange1To1() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("maxDivisor", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(1))
                .andExpect(jsonPath("$.to").value(1))
                .andExpect(jsonPath("$.result").value(1));
    }

    @Test
    void minDivisor_6_maxDivisor_8_returnsCorrectResult() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("minDivisor", "6")
                        .param("maxDivisor", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.from").value(6))
                .andExpect(jsonPath("$.to").value(8))
                .andExpect(jsonPath("$.result").value(168));
    }

    @Test
    void minDivisor_0_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("minDivisor", "0")
                        .param("maxDivisor", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid range"));
    }

    @Test
    void minDivisor_negative_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("minDivisor", "-5")
                        .param("maxDivisor", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid range"));
    }

    @Test
    void maxDivisor_lessThanMinDivisor_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("minDivisor", "10")
                        .param("maxDivisor", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Invalid range"));
    }

    @Test
    void maxDivisor_nonNumeric_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("maxDivisor", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void minDivisor_nonNumeric_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/smallest-multiple")
                        .param("minDivisor", "abc"))
                .andExpect(status().isBadRequest());
    }
}