package com.bill_app.dto;

import lombok.Data;

@Data
public class NumberPredictionRequest {
    private Long userId;
    private String provider;        // e.g., "UK49"
    private String numbers;         // comma-separated numbers, e.g., "5,12,33"
    private String description;     // optional
}
