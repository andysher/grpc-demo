package com.example.grpcdemoclient.controller;

import com.example.grpcdemoclient.dto.ApiResponse;
import com.example.grpcdemoclient.dto.FibonacciResponse;
import com.example.grpcdemoclient.service.GrpcClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@RestController
@RequestMapping("/api")
@Tag(name = "Fibonacci API", description = "Fibonacci sequence calculation endpoints")
public class FibonacciController {

    private final GrpcClientService grpcClientService;

    @Autowired
    public FibonacciController(GrpcClientService grpcClientService) {
        this.grpcClientService = grpcClientService;
    }

    @GetMapping("/fibonacci")
    @Operation(
        summary = "Calculate Fibonacci sequence",
        description = "Returns the first N numbers of the Fibonacci sequence"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully calculated Fibonacci sequence"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input parameter"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<FibonacciResponse>> getFibonacci(
            @Parameter(description = "Number of Fibonacci numbers to calculate", required = false)
            @RequestParam(defaultValue = "4") @Min(value = 0, message = "digits must be non-negative") 
            @Max(value = 93, message = "digits must be <= 93 to avoid overflow") Integer digits) {
        try {
            var numbers = grpcClientService.getFibonacci(digits);
            FibonacciResponse response = new FibonacciResponse(numbers);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to calculate Fibonacci sequence: " + e.getMessage()));
        }
    }
}
