package com.revtickets.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revtickets.booking.model.Booking;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureWebMvc
@AutoConfigureWireMock(port = 0)
@TestPropertySource(properties = {
    "spring.cloud.consul.enabled=false",
    "spring.cloud.consul.discovery.enabled=false",
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class BookingServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createBooking_IntegrationTest() throws Exception {
        // Given - Mock external service responses
        stubFor(get(urlMatching("/api/users/.*"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"id\":1,\"name\":\"Test User\",\"email\":\"test@example.com\"}")));

        stubFor(get(urlMatching("/api/bookings/.*/details"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody("{\"movieName\":\"Test Movie\",\"venueName\":\"Test Venue\",\"showTime\":\"2024-01-01 18:00\",\"numberOfSeats\":2,\"seatNumbers\":\"A1,A2\",\"totalAmount\":100.0}")));

        Booking booking = new Booking();
        booking.setUserId(1L);
        booking.setShowId(1L);
        booking.setSeatNumbers("A1,A2");
        booking.setNumberOfSeats(2);
        booking.setTotalAmount(100.0);

        // When & Then
        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.showId").value(1))
                .andExpect(jsonPath("$.seatNumbers").value("A1,A2"));
    }

    @Test
    void getAllBookings_IntegrationTest() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}