package org.azurtian.hms.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HmsIntegrationTests {
    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void anonymousRequestIsRejectedAndStaffCannotListUsers() throws Exception {
        mvc.perform(get("/api/system/users")).andExpect(status().isForbidden());
        String staffToken = login("staff", "Staff@123");
        mvc.perform(get("/api/system/users").header("Authorization", bearer(staffToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void swaggerDocsArePublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void scopedFloorAndRoomQueriesReturnOnlyAssignedStaffFloor() throws Exception {
        String staffToken = login("staff", "Staff@123");
        JsonNode floors = data(mvc.perform(get("/api/hotel/floors").header("Authorization", bearer(staffToken)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(floors).hasSize(1);

        long floorId = floors.get(0).get("id").asLong();
        JsonNode rooms = data(mvc.perform(get("/api/hotel/rooms?floorId=" + floorId).header("Authorization", bearer(staffToken)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(rooms).isNotEmpty();
    }

    @Test
    void invalidOutOfServiceTransitionIsRejectedWithoutOverride() throws Exception {
        String managerToken = login("manager", "Manager@123");
        String staffToken = login("staff", "Staff@123");
        mvc.perform(put("/api/hotel/rooms/1/status")
                        .header("Authorization", bearer(managerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"OUT_OF_SERVICE\",\"sourceClient\":\"test\"}"))
                .andExpect(status().isOk());

        mvc.perform(put("/api/hotel/rooms/1/status")
                        .header("Authorization", bearer(staffToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"OCCUPIED\",\"sourceClient\":\"test\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkInAndCheckoutUpdateRoomLifecycle() throws Exception {
        String staffToken = login("staff", "Staff@123");
        JsonNode checkIn = data(mvc.perform(post("/api/hotel/rooms/2/check-in")
                        .header("Authorization", bearer(staffToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"guestName\":\"Ada Lovelace\",\"phone\":\"10086\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());

        mvc.perform(post("/api/hotel/check-ins/" + checkIn.get("id").asLong() + "/checkout")
                        .header("Authorization", bearer(staffToken)))
                .andExpect(status().isOk());

        JsonNode room = data(mvc.perform(get("/api/hotel/rooms/2").header("Authorization", bearer(staffToken)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(room.get("status").asText()).isEqualTo("VACANT_DIRTY");
    }

    private String login(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        JsonNode data = data(mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        return data.get("token").asText();
    }

    private JsonNode data(String body) throws Exception {
        return objectMapper.readTree(body).get("data");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
