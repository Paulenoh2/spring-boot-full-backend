package com.bill_app.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class AuthRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private LocalDate birthDate;
    private String gender;
}