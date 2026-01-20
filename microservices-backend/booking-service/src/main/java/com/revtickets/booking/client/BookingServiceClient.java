package com.revtickets.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "booking-service")
public interface BookingServiceClient {
    
    @GetMapping("/api/bookings/{id}/details")
    Map<String, Object> getBookingDetails(@PathVariable("id") Long id);
}