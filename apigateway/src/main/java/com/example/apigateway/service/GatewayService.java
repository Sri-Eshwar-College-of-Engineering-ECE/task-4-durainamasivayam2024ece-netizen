package com.example.apigateway.service;

import com.example.apigateway.dto.ApiResponse;
import com.example.apigateway.model.User;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class GatewayService {
    
    // Simulate routing to different microservices
    public ApiResponse<Map<String, Object>> routeToUserService(String path, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "user-service");
        response.put("path", path);
        response.put("user", user.getUsername());
        response.put("role", user.getRole());
        response.put("message", "Routed to User Service successfully");
        
        return new ApiResponse<>(true, "Request processed by API Gateway", response);
    }
    
    public ApiResponse<Map<String, Object>> routeToOrderService(String path, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "order-service");
        response.put("path", path);
        response.put("user", user.getUsername());
        response.put("role", user.getRole());
        response.put("message", "Routed to Order Service successfully");
        
        return new ApiResponse<>(true, "Request processed by API Gateway", response);
    }
    
    public ApiResponse<Map<String, Object>> routeToProductService(String path, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "product-service");
        response.put("path", path);
        response.put("user", user.getUsername());
        response.put("role", user.getRole());
        response.put("message", "Routed to Product Service successfully");
        
        return new ApiResponse<>(true, "Request processed by API Gateway", response);
    }
    
    public ApiResponse<Map<String, Object>> routeToAdminService(String path, User user) {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "admin-service");
        response.put("path", path);
        response.put("user", user.getUsername());
        response.put("role", user.getRole());
        response.put("message", "Routed to Admin Service successfully");
        
        return new ApiResponse<>(true, "Request processed by API Gateway", response);
    }
}