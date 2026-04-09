package com.example.apigateway.controller;

import com.example.apigateway.dto.ApiResponse;
import com.example.apigateway.model.User;
import com.example.apigateway.service.GatewayService;
import com.example.apigateway.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class GatewayController {
    
    private final GatewayService gatewayService;
    private final UserService userService;
    
    public GatewayController(GatewayService gatewayService, UserService userService) {
        this.gatewayService = gatewayService;
        this.userService = userService;
    }
    
    private User getCurrentUser() {
        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return userService.findByUsername(userDetails.getUsername());
    }
    
    // Public endpoints
    @GetMapping("/public/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(new ApiResponse<>(true, "API Gateway is running", "OK"));
    }
    
    @GetMapping("/public/info")
    public ResponseEntity<ApiResponse<Map<String, String>>> getInfo() {
        Map<String, String> info = Map.of(
            "name", "API Gateway",
            "version", "1.0.0",
            "description", "JWT Authentication Gateway"
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Gateway info", info));
    }
    
    // User endpoints (accessible by USER, MODERATOR, ADMIN)
    @GetMapping("/user/profile")
    @PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<User>> getUserProfile() {
        User user = getCurrentUser();
        return ResponseEntity.ok(new ApiResponse<>(true, "User profile retrieved", user));
    }
    
    @GetMapping("/user/dashboard")
    @PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserDashboard() {
        User user = getCurrentUser();
        Map<String, Object> dashboard = Map.of(
            "welcome", "Welcome to User Dashboard",
            "username", user.getUsername(),
            "role", user.getRole()
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Dashboard retrieved", dashboard));
    }
    
    // Service routing examples
    @GetMapping("/user/service/{serviceName}")
    @PreAuthorize("hasAnyRole('USER', 'MODERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> routeToUserService(@PathVariable String serviceName) {
        User user = getCurrentUser();
        ApiResponse<Map<String, Object>> response = gatewayService.routeToUserService("/user/service/" + serviceName, user);
        return ResponseEntity.ok(response);
    }
    
    // Moderator endpoints (accessible by MODERATOR and ADMIN)
    @GetMapping("/mod/content")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getModeratorContent() {
        User user = getCurrentUser();
        Map<String, Object> content = Map.of(
            "message", "Moderator content",
            "moderator", user.getUsername(),
            "permissions", "Can moderate content"
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Moderator content retrieved", content));
    }
    
    @GetMapping("/mod/reports")
    @PreAuthorize("hasAnyRole('MODERATOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getReports() {
        User user = getCurrentUser();
        ApiResponse<Map<String, Object>> response = gatewayService.routeToAdminService("/mod/reports", user);
        return ResponseEntity.ok(response);
    }
    
    // Admin endpoints (accessible only by ADMIN)
    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllUsers() {
        User user = getCurrentUser();
        Map<String, Object> adminData = Map.of(
            "message", "Admin - All users data",
            "admin", user.getUsername(),
            "totalUsers", 100,
            "activeUsers", 75
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "Admin data retrieved", adminData));
    }
    
    @GetMapping("/admin/settings")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminSettings() {
        User user = getCurrentUser();
        ApiResponse<Map<String, Object>> response = gatewayService.routeToAdminService("/admin/settings", user);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/admin/users/{userId}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> updateUserRole(
            @PathVariable Long userId, 
            @RequestParam String role) {
        Map<String, String> result = Map.of(
            "userId", userId.toString(),
            "newRole", role,
            "message", "User role updated successfully"
        );
        return ResponseEntity.ok(new ApiResponse<>(true, "User role updated", result));
    }
}