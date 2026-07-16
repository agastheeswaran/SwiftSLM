package com.swiftvalidator.scenario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.swiftvalidator.app.SwiftIntelligentValidatorApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
        classes = SwiftIntelligentValidatorApplication.class,
        properties = {
                "spring.autoconfigure.exclude=" +
                        "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
                        "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration," +
                        "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
        })
@AutoConfigureMockMvc(addFilters = false)
class SpringApiScenarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validationApiAcceptsMtRequestAndListEndpointIsPaged() throws Exception {
        String body = """
                {
                  "requestId":"REQ-SPRING-1",
                  "messageStandard":"MT",
                  "messageFamily":"PAYMENT",
                  "messageType":"MT103",
                  "messageVersion":"SR2026",
                  "validationProfile":"DEFAULT_MT",
                  "enableLinkageValidation":false,
                  "enableSemanticValidation":true,
                  "enableAnomalyDetection":false,
                  "message":"{1:F01BANKBEBBAXXX0000000000}{2:I103FOOBARXXAXXXN}{4:\\n:20:TRN1\\n:32A:260716USD123,45\\n-}"
                }
                """;

        mockMvc.perform(post("/api/v1/swift/messages/validate")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value("REQ-SPRING-1"));

        mockMvc.perform(get("/api/v1/swift/validations?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void openApiEndpointIsAvailable() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }
}
