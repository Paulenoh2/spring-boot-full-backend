package com.bill_app.soccer;



import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class MatchPrediction {
    private String matchName;
    private String scorePrediction;
    private String soccerCode;       // <-- add this
}
