package com.revtickets.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revtickets.booking.client.BookingServiceClient;
import com.revtickets.booking.client.EventServiceClient;
import com.revtickets.booking.client.UserServiceClient;
import com.revtickets.booking.model.Booking;
import com.revtickets.booking.repository.NotificationRepository;
import com.revtickets.booking.service.BookingService;
import com.revtickets.booking.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookingController.class)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookingService bookingService;

    @MockBean
    private EmailService emailService;

    @MockBean
    private UserServiceClient userServiceClient;

    @MockBean
    private EventServiceClient eventServiceClient;

    @MockBean
    private BookingServiceClient bookingServiceClient;

    @MockBean
    private NotificationRepository notificationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Booking booking;

    @BeforeEach
    void setUp() {
        booking = new Booking();
        booking.setId(1L);
        booking.setUserId(1L);
        booking.setShowId(1L);
        booking.setSeatNumbers("A1,A2");
        booking.setNumberOfSeats(2);
        booking.setTotalAmount(100.0);
        booking.setStatus(Booking.BookingStatus.PENDING);
    }

    @Test
    void getAllBookings_Success() throws Exception {
        // Given
        List<Booking> bookings = Arrays.asList(booking);
        when(bookingService.getAllBookings()).thenReturn(bookings);

        // When & Then
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].userId").value(1))
                .andExpect(jsonPath("$[0].seatNumbers").value("A1,A2"));
    }

    @Test
    void createBooking_Success() throws Exception {
        // Given
        when(bookingService.createBooking(any(Booking.class))).thenReturn(booking);

        // When & Then
        mockMvc.perform(post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void getBookingById_Success() throws Exception {
        // Given
        when(bookingService.getBookingById(1L)).thenReturn(booking);

        // When & Then
        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void getBookingDetails_Success() throws Exception {
        // Given
        when(bookingService.getBookingById(1L)).thenReturn(booking);
        when(eventServiceClient.getShowById(1L)).thenReturn(Map.of("id", 1L, "eventId", 1L, "venueId", 1L, "showTime", "2024-01-01 18:00"));
        when(eventServiceClient.getEventById(1L)).thenReturn(Map.of("title", "Test Movie", "language", "English"));
        when(eventServiceClient.getVenueById(1L)).thenReturn(Map.of("name", "Test Venue", "address", "Test Address"));

        // When & Then
        mockMvc.perform(get("/api/bookings/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.movieName").value("Test Movie"))
                .andExpect(jsonPath("$.venueName").value("Test Venue"));
    }

    @Test
    void confirmBooking_Success() throws Exception {
        // Given
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        when(bookingService.confirmBooking(1L, "PAY-123")).thenReturn(booking);

        // When & Then
        mockMvc.perform(put("/api/bookings/1/confirm")
                .param("paymentId", "PAY-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    void deleteBooking_Success() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/bookings/1"))
                .andExpect(status().isOk());
    }
}