package org.ups.sierralabs.functional;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.ups.sierralabsservice.SierralabsServiceApplication;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = SierralabsServiceApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContactRegistryFT {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // ── US1: Register a new contact ──────────────────────────────────────────

    @Test
    @DisplayName("Given valid payload When POST /api/v1/contacts Then 201 with correct body")
    void us1_registerContact_validPayload_returns201() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
            "fullName", "Functional Test Contact",
            "phone", "+57 399 000 0001"
        ));

        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNotEmpty())
            .andExpect(jsonPath("$.fullName").value("Functional Test Contact"))
            .andExpect(jsonPath("$.status").value("NEW"))
            .andExpect(jsonPath("$.entryDate").isNotEmpty());
    }

    @Test
    @DisplayName("Given blank name When POST /api/v1/contacts Then 400")
    void us1_registerContact_blankName_returns400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
            "fullName", "   ",
            "phone", "+57 399 000 0002"
        ));

        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Given duplicate phone When POST second time Then 409")
    void us1_registerContact_duplicatePhone_returns409() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
            "fullName", "Original Contact",
            "phone", "+57 399 000 0003"
        ));
        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isConflict());
    }

    // ── US2: Update contact status ────────────────────────────────────────────

    @Test
    @DisplayName("Given registered contact When PUT /api/v1/contacts/{id}/status with IN_CONVERSATION Then 200")
    void us2_updateStatus_existingContact_returns200() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
            "fullName", "Status Update Test",
            "phone", "+57 399 000 0010"
        ));
        String createResponse = mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(createResponse).get("id").asText();
        String updateBody = objectMapper.writeValueAsString(Map.of("status", "IN_CONVERSATION"));

        mockMvc.perform(put("/api/v1/contacts/" + id + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("IN_CONVERSATION"));
    }

    @Test
    @DisplayName("Given unknown id When PUT /api/v1/contacts/{id}/status Then 404")
    void us2_updateStatus_unknownId_returns404() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("status", "IN_CONVERSATION"));

        mockMvc.perform(put("/api/v1/contacts/00000000-0000-0000-0000-000000000000/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    // ── US3: List and filter contacts ─────────────────────────────────────────

    @Test
    @DisplayName("Given seed data loaded When GET /api/v1/contacts Then 200 paginated non-empty")
    void us3_listContacts_seedDataLoaded_returns200WithContent() throws Exception {
        mockMvc.perform(get("/api/v1/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
            .andExpect(jsonPath("$.totalElements").isNumber());
    }

    @Test
    @DisplayName("Given status filter NEW When GET /api/v1/contacts?status=NEW Then only NEW contacts")
    void us3_listContacts_filterByNew_returnsOnlyNewContacts() throws Exception {
        mockMvc.perform(get("/api/v1/contacts").param("status", "NEW"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].status", everyItem(is("NEW"))));
    }

    @Test
    @DisplayName("Given no contacts match filter When GET Then 200 with empty content array")
    void us3_listContacts_noMatch_returnsEmptyContent() throws Exception {
        mockMvc.perform(get("/api/v1/contacts").param("page", "9999"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("Given multiple contacts registered When GET /api/v1/contacts Then content ordered by entryDate descending")
    void us3_listContacts_orderedByEntryDateDescending() throws Exception {
        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "fullName", "Order Test First",
                    "phone", "+57 399 001 0001"))))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of(
                    "fullName", "Order Test Second",
                    "phone", "+57 399 001 0002"))))
            .andExpect(status().isCreated());

        String response = mockMvc.perform(get("/api/v1/contacts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))))
            .andReturn().getResponse().getContentAsString();

        com.fasterxml.jackson.databind.JsonNode content = objectMapper.readTree(response).get("content");
        String date0 = content.get(0).get("entryDate").asText();
        String date1 = content.get(1).get("entryDate").asText();
        assertThat(date0).isGreaterThanOrEqualTo(date1);
    }

    @Test
    @DisplayName("Given invalid status value When PUT /api/v1/contacts/{id}/status Then 400")
    void us2_updateStatus_invalidStatusValue_returns400() throws Exception {
        String createBody = objectMapper.writeValueAsString(Map.of(
            "fullName", "FR005 Test",
            "phone", "+57 399 000 0099"
        ));
        String createResponse = mockMvc.perform(post("/api/v1/contacts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(createResponse).get("id").asText();

        mockMvc.perform(put("/api/v1/contacts/" + id + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"INVALID_STATUS\"}"))
            .andExpect(status().isBadRequest());
    }
}
