// src/main/java/com/bill_app/send_money/Beneficiary.java
package com.bill_app.send_money;

import jakarta.persistence.*;
import lombok.Data;
import com.bill_app.user.User;

import java.time.LocalDateTime;

@Entity
@Data
public class Beneficiary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String recipientId; // could be username, account number, or wallet ID

    private String recipientName;
    private String email;
    private String phoneNumber;
    private String bankName;
    private String accountNumber;
    private String recipientType; // "USER", "BANK", "MOBILE_WALLET"

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
