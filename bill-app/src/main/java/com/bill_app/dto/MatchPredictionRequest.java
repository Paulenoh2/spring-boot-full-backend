package com.bill_app.dto;

import lombok.Data;
import java.util.List;

@Data
public class MatchPredictionRequest {
    private String matchName;
    private String scorePrediction;
    private String soccerCode; // optional
}

