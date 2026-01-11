package com.bill_app.dto;

import com.bill_app.soccer.MatchPrediction;
import lombok.Data;
import java.util.List;

@Data
public class SoccerPredictionRequest {
    private Long userId;
    private List<MatchPrediction> entries;
}
