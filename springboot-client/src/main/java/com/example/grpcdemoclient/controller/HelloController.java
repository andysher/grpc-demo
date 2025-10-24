package com.example.grpcdemoclient.controller;

import com.example.grpcdemoclient.dto.ApiResponse;
import com.example.grpcdemoclient.dto.HelloResponse;
import com.example.grpcdemoclient.service.GrpcClientService;
import demo.Service.Language;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Hello API", description = "Hello service endpoints")
public class HelloController {

    private final GrpcClientService grpcClientService;

    @Autowired
    public HelloController(GrpcClientService grpcClientService) {
        this.grpcClientService = grpcClientService;
    }

    @GetMapping("/hello/{name}")
    @Operation(
        summary = "Say hello to a person",
        description = "Returns a greeting message for the specified name with optional language support"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successfully retrieved greeting"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<HelloResponse>> sayHello(
            @Parameter(description = "Name of the person to greet", required = true)
            @PathVariable String name,
            @Parameter(description = "Language for the greeting (EN, ES, FR)", required = false)
            @RequestParam(defaultValue = "EN") String language) {
        try {
            Language lang;
            try {
                lang = Language.valueOf(language.toUpperCase());
            } catch (IllegalArgumentException e) {
                lang = Language.EN; // Default to EN if invalid language provided
            }
            
            HelloResponse response = grpcClientService.sayHelloWithTimestamp(name, lang);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to get greeting: " + e.getMessage()));
        }
    }
}
