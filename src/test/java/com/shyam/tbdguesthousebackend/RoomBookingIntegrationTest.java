package com.shyam.tbdguesthousebackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RoomBookingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bookingTwoOfEightLeavesSixRemainingAndRejectsOverbooking() throws Exception {
        // 1. Create room type with 8 available rooms
        mockMvc.perform(post("/api/v1/room-types")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "name": "Deluxe",
                      "night": "2026-12-25",
                      "checkInTime": "14:00",
                      "availableRooms": 8
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.remainingRooms").value(8));

        // 2. Book 2 rooms
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "roomType": "Deluxe",
                      "night": "2026-12-25",
                      "rooms": 2,
                      "devoteeName": "Asha Nair",
                      "phoneNumber": "+919876543210"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roomsBooked").value(2));

        // 3. Verify 6 rooms remain
        mockMvc.perform(get("/api/v1/room-types/Deluxe")
                .param("night", "2026-12-25"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalRooms").value(8))
            .andExpect(jsonPath("$.remainingRooms").value(6));

        // 4. Attempt to book 7 rooms -> rejected with consistent JSON error format
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "roomType": "Deluxe",
                      "night": "2026-12-25",
                      "rooms": 7,
                      "devoteeName": "Rohan Menon",
                      "phoneNumber": "+919123456789"
                    }
                    """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.error").value("Conflict"))
            .andExpect(jsonPath("$.message").exists())
            .andExpect(jsonPath("$.path").value("/api/v1/bookings"));
    }

    @Test
    void invalidInputReturnsConsistentBadRequestError() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "roomType": "",
                      "night": "2026-12-25",
                      "rooms": 0,
                      "devoteeName": "",
                      "phoneNumber": "abc"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.details").isArray());
    }
}