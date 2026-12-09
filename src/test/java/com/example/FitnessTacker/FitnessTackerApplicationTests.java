package com.example.FitnessTacker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.FitnessTacker.dao.ActivityJdbcDao;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FitnessTackerApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ActivityJdbcDao activityJdbcDao;

    @Test
    void applicationContextLoads() {
    }

    @Test
    void jdbcDaoRunsAgainstTheIntegrationTestDatabase() {
        org.junit.jupiter.api.Assertions.assertEquals(0L,
                activityJdbcDao.countActivitiesForUser("no-such-user"));
    }

    @Test
    void protectedActivityApiRejectsAnonymousRequests() throws Exception {
        mockMvc.perform(get("/api/activities"))
                .andExpect(status().isForbidden());
    }

    @Test
    void corsDoesNotAllowAnUnlistedOrigin() throws Exception {
        mockMvc.perform(options("/api/activities")
                        .header(HttpHeaders.ORIGIN, "https://untrusted.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void corsAllowsConfiguredOrigin() throws Exception {
        mockMvc.perform(options("/api/activities")
                        .header(HttpHeaders.ORIGIN, "http://localhost:8080")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "http://localhost:8080"));
    }
}
