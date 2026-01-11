package com.bill_app.dto;

import lombok.Data;

@Data
public class ProfessionalRequest {
    private Long userId;
    private String name;
    private String professionType;
    private String specialization;
    private String location;
    private String profileImageUrl;
    private Double rating;
    private String availability;
    private String email;
    private String phoneNumber;
}
