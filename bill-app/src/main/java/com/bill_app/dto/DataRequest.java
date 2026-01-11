package com.bill_app.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DataRequest {
    private String provider;
    private String phoneNumber;
    private BigDecimal amount;
    private boolean saveAsBeneficiary;
    private String country;
}
