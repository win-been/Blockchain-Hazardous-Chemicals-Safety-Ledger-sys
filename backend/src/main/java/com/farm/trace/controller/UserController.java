package com.farm.trace.controller;

import com.farm.trace.dto.ApiResponse;
import com.farm.trace.dto.LoginRequest;
import com.farm.trace.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/info")
    public ApiResponse<?> getUserInfo(HttpServletRequest request) {
        String username = (String) request.getAttribute("username");
        String role = (String) request.getAttribute("role");
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("role", role);
        return ApiResponse.success(data);
    }
}
