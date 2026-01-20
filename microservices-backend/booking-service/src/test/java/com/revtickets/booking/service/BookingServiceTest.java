package com.revtickets.booking.service;

import com.revtickets.booking.model.Booking;
import com.revtickets.booking.model.Seat;
import com.revtickets.booking.repository.BookingRepository;
import com.revtickets.booking.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private BookingService bookingService;

    private Booking booking;
    private Seat seat;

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

        seat = new Seat();
        seat.setId(1L);
        seat.setSeatNumber("A1");
        seat.setShowId(1L);
        seat.setIsBooked(false);
    }

    @Test
    void getAllBookings_Success() {
        // Given
        List<Booking> bookings = Arrays.asList(booking);
        when(bookingRepository.findAll()).thenReturn(bookings);

        // When
        List<Booking> result = bookingService.getAllBookings();

        // Then
        assertEquals(1, result.size());
        assertEquals(booking, result.get(0));
        verify(bookingRepository).findAll();
    }

    @Test
    void createBooking_Success() {
        // Given
        List<Seat> seats = Arrays.asList(seat);
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(seatRepository.findByShowId(1L)).thenReturn(seats);
        when(seatRepository.save(any(Seat.class))).thenReturn(seat);

        // When
        Booking result = bookingService.createBooking(booking);

        // Then
        assertNotNull(result);
        assertEquals(booking.getId(), result.getId());
        verify(bookingRepository).save(booking);
        verify(seatRepository).findByShowId(1L);
        verify(seatRepository, times(2)).save(any(Seat.class)); // A1 and A2
    }

    @Test
    void getBookingById_Success() {
        // Given
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        // When
        Booking result = bookingService.getBookingById(1L);

        // Then
        assertEquals(booking, result);
        verify(bookingRepository).findById(1L);
    }

    @Test
    void getBookingById_NotFound() {
        // Given
        when(bookingRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> bookingService.getBookingById(1L));
        assertEquals("Booking not found", exception.getMessage());
    }

    @Test
    void confirmBooking_Success() {
        // Given
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);

        // When
        Booking result = bookingService.confirmBooking(1L, "PAY-123");

        // Then
        assertEquals(Booking.BookingStatus.CONFIRMED, result.getStatus());
        assertEquals("PAY-123", result.getPaymentId());
        verify(bookingRepository).save(booking);
    }

    @Test
    void cancelBooking_Success() {
        // Given
        List<Seat> seats = Arrays.asList(seat);
        seat.setBookingId(1L);
        seat.setIsBooked(true);
        
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenReturn(booking);
        when(seatRepository.findByShowId(1L)).thenReturn(seats);

        // When
        bookingService.cancelBooking(1L);

        // Then
        verify(bookingRepository).save(booking);
        verify(seatRepository).save(seat);
        assertFalse(seat.getIsBooked());
        assertNull(seat.getBookingId());
    }
}