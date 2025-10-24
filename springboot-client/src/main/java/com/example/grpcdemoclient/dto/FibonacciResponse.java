package com.example.grpcdemoclient.dto;

import java.util.List;

public class FibonacciResponse {
    private List<Long> numbers;
    private int count;

    public FibonacciResponse() {}

    public FibonacciResponse(List<Long> numbers) {
        this.numbers = numbers;
        this.count = numbers != null ? numbers.size() : 0;
    }

    public List<Long> getNumbers() {
        return numbers;
    }

    public void setNumbers(List<Long> numbers) {
        this.numbers = numbers;
        this.count = numbers != null ? numbers.size() : 0;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}
