package com.bill_app.airtime_data;


import com.bill_app.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "airtime_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AirtimeTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String provider;        // e.g., VODACOM, MTN
    private String phoneNumber;     // formatted phone (e.g., 0821234567)
    private String country;         // e.g., ZA

    @Column(precision = 19, scale = 2)
    private BigDecimal amount;      // using BigDecimal for money

    private boolean beneficiarySaved;

    private String status;          // e.g., PENDING, SUCCESS, FAILED

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
}
