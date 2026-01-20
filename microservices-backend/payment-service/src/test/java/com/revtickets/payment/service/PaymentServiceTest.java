package com.revtickets.payment.service;

import com.revtickets.payment.model.Payment;
import com.revtickets.payment.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment payment;

    @BeforeEach
    void setUp() {
        payment = new Payment();
        payment.setId(1L);
        payment.setBookingId(1L);
        payment.setAmount(100.0);
        payment.setPaymentMethod(Payment.PaymentMethod.CREDIT_CARD);
        payment.setStatus(Payment.PaymentStatus.PENDING);
    }

    @Test
    void processPayment_Success() {
        // Given
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // When
        Payment result = paymentService.processPayment(payment);

        // Then
        assertNotNull(result);
        assertNotNull(result.getPaymentId());
        assertTrue(result.getPaymentId().startsWith("PAY-"));
        assertEquals(Payment.PaymentStatus.SUCCESS, result.getStatus());
        verify(paymentRepository).save(payment);
    }

    @Test
    void getPaymentById_Success() {
        // Given
        payment.setPaymentId("PAY-123");
        when(paymentRepository.findByPaymentId("PAY-123")).thenReturn(Optional.of(payment));

        // When
        Payment result = paymentService.getPaymentById("PAY-123");

        // Then
        assertEquals(payment, result);
        verify(paymentRepository).findByPaymentId("PAY-123");
    }

    @Test
    void getPaymentById_NotFound() {
        // Given
        when(paymentRepository.findByPaymentId("PAY-123")).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> paymentService.getPaymentById("PAY-123"));
        assertEquals("Payment not found", exception.getMessage());
    }

    @Test
    void getPaymentByBookingId_Success() {
        // Given
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.of(payment));

        // When
        Payment result = paymentService.getPaymentByBookingId(1L);

        // Then
        assertEquals(payment, result);
        verify(paymentRepository).findByBookingId(1L);
    }

    @Test
    void getPaymentByBookingId_NotFound() {
        // Given
        when(paymentRepository.findByBookingId(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> paymentService.getPaymentByBookingId(1L));
        assertEquals("Payment not found", exception.getMessage());
    }
}