package com.insurance.clientpolicy;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Runs against a throwaway SQLite file seeded with the demo data (client 1 holds policy type 1 for 2025-2035). */
@SpringBootTest(properties = "app.db.path=target/test-${random.uuid}.db")
@AutoConfigureMockMvc
class MappingApiTest {

    @Autowired MockMvc mvc;

    private String body(Object client, Object type, String start, String end) {
        return "{\"clientId\":%s,\"policyTypeId\":%s,\"startDate\":\"%s\",\"endDate\":\"%s\"}"
                .formatted(client, type, start, end);
    }

    private void post(String json, int expected) throws Exception {
        mvc.perform(post("/api/mappings").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(expected));
    }

    @Test
    void rejectsUnknownIds() throws Exception {
        post(body(999, 1, "2030-01-01", "2031-01-01"), 400);
        post(body(1, 999, "2030-01-01", "2031-01-01"), 400);
    }

    @Test
    void rejectsBadDates() throws Exception {
        post(body(2, 1, "2030-01-01", "2030-01-01"), 400);   // end not after start
        post(body(2, 1, "2030-01-01", "2029-01-01"), 400);
        post(body(2, 1, "01/01/2030", "2031-01-01"), 400);   // wrong format
        post(body(2, 1, "2030-02-31", "2031-01-01"), 400);   // not a real date
    }

    @Test
    void rejectsOverlapButAllowsBackToBackRenewal() throws Exception {
        post(body(1, 1, "2030-01-01", "2031-01-01"), 409);   // inside 2025-2035
        post(body(2, 2, "2030-01-01", "2031-01-01"), 201);
        post(body(2, 2, "2031-01-01", "2032-01-01"), 201);   // starts the day the last one ends
    }

    @Test
    void updatesAndDeletes() throws Exception {
        mvc.perform(put("/api/mappings/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startDate\":\"2025-01-01\",\"endDate\":\"2036-01-01\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.endDate").value("2036-01-01"));
        mvc.perform(put("/api/mappings/9999").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"startDate\":\"2025-01-01\",\"endDate\":\"2036-01-01\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/mappings/10")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/mappings/10")).andExpect(status().isNotFound());
        mvc.perform(get("/api/mappings?clientId=999")).andExpect(status().isNotFound());
    }
}
