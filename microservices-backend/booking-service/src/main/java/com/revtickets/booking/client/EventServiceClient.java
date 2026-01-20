package com.revtickets.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "event-service")
public interface EventServiceClient {
    
    @GetMapping("/api/shows/{id}")
    Map<String, Object> getShowById(@PathVariable("id") Long id);
    
    @GetMapping("/api/events/{id}")
    Map<String, Object> getEventById(@PathVariable("id") Object eventId);
    
    @GetMapping("/api/venues/{id}")
    Map<String, Object> getVenueById(@PathVariable("id") Object venueId);
}