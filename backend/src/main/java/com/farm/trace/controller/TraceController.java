package com.farm.trace.controller;

import com.farm.trace.dto.ApiResponse;
import com.farm.trace.dto.TraceRequest;
import com.farm.trace.service.TraceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/trace")
public class TraceController {

    @Autowired
    private TraceService traceService;

    @PostMapping("/create")
    public ApiResponse<?> createProduct(@Valid @RequestBody TraceRequest request,
                                        HttpServletRequest httpRequest) {
        String username = (String) httpRequest.getAttribute("username");
        String role = (String) httpRequest.getAttribute("role");
        return traceService.createProduct(request, username, role);
    }

    @PostMapping("/add")
    public ApiResponse<?> addTraceInfo(@Valid @RequestBody TraceRequest request,
                                       HttpServletRequest httpRequest) {
        String username = (String) httpRequest.getAttribute("username");
        String role = (String) httpRequest.getAttribute("role");
        return traceService.addTraceInfo(request, username, role);
    }

    @GetMapping("/query/{productId}")
    public ApiResponse<?> queryTrace(@PathVariable String productId) {
        return traceService.queryTrace(productId);
    }

    @GetMapping("/list")
    public ApiResponse<?> getProductList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return traceService.getProductList(keyword, status);
    }

    @GetMapping("/stats")
    public ApiResponse<?> getStats() {
        return traceService.getStats();
    }
}
