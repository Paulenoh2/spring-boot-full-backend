package com.bill_app.dto;



import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirtimeResponse {
    private String message;
    private Long transactionId;
}
