package com.bill_app.dto;

import lombok.Data;

@Data
public class CodePredictionRequest {
    private String provider;
    private String code;
    private String description;
    private Long userId; // This must match your frontend
}