package com.example.grpcdemoclient.service;

import demo.DemoServiceGrpc;
import demo.Service.FibonacciRequest;
import demo.Service.FibonacciResponse;
import demo.Service.HelloRequest;
import demo.Service.HelloResponse;
import demo.Service.Language;
import io.grpc.ManagedChannel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GrpcClientService {

    private final DemoServiceGrpc.DemoServiceBlockingStub demoServiceStub;

    @Autowired
    public GrpcClientService(ManagedChannel grpcChannel) {
        this.demoServiceStub = DemoServiceGrpc.newBlockingStub(grpcChannel);
    }

    public String sayHello(String name) {
        return sayHello(name, Language.EN);
    }

    public String sayHello(String name, Language language) {
        try {
            HelloRequest request = HelloRequest.newBuilder()
                    .setName(name)
                    .setLanguage(language)
                    .build();

            HelloResponse response = demoServiceStub.sayHello(request);
            return response.getMessage();
        } catch (Exception e) {
            throw new RuntimeException("Failed to call gRPC SayHello service", e);
        }
    }

    public com.example.grpcdemoclient.dto.HelloResponse sayHelloWithTimestamp(String name, Language language) {
        try {
            HelloRequest request = HelloRequest.newBuilder()
                    .setName(name)
                    .setLanguage(language)
                    .build();

            HelloResponse response = demoServiceStub.sayHello(request);
            return new com.example.grpcdemoclient.dto.HelloResponse(
                    response.getMessage(),
                    response.getTimestamp()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to call gRPC SayHello service", e);
        }
    }

    public List<Long> getFibonacci(int digits) {
        try {
            FibonacciRequest request = FibonacciRequest.newBuilder()
                    .setDigits(digits)
                    .build();

            FibonacciResponse response = demoServiceStub.getFibonacci(request);
            return response.getNumbersList();
        } catch (Exception e) {
            throw new RuntimeException("Failed to call gRPC GetFibonacci service", e);
        }
    }
}
