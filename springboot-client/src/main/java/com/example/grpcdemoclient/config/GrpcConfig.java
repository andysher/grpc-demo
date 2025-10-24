package com.example.grpcdemoclient.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class GrpcConfig {

    @Value("${grpc.client.demo-service.address:localhost:50051}")
    private String grpcServerAddress;

    @Bean
    public ManagedChannel grpcChannel() {
        // Remove 'static://' prefix if present
        String address = grpcServerAddress.replace("static://", "");
        
        return ManagedChannelBuilder.forTarget(address)
                .usePlaintext()
                .maxInboundMessageSize(4 * 1024 * 1024) // 4MB
                .keepAliveTime(30, TimeUnit.SECONDS)
                .keepAliveTimeout(5, TimeUnit.SECONDS)
                .keepAliveWithoutCalls(true)
                .build();
    }
}
