package com.revtickets.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "user-service")
public interface UserServiceClient {
    
    @PostMapping("/api/users/validate")
    Map<String, Object> validateUser(@RequestBody Map<String, String> credentials);
    
    @PostMapping("/api/users")
    Map<String, Object> createUser(@RequestBody Object request);
    
    @GetMapping("/api/users/email/{email}")
    Map<String, Object> getUserByEmail(@PathVariable("email") String email);
    
    @PutMapping("/api/users/{id}/password")
    void updateUserPassword(@PathVariable("id") Object id, @RequestBody Map<String, String> updateData);
}