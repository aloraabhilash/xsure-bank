package com.xsurebank.xsure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// No need of body for the bellow because we're using Lombok. It avoids the boilerplate code for getters, setters, etc.

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;

    private String lastName;

    private String otherName;

    private String gender;

    private String address;

    private String stateOfOrigin;

    private String accountNumber;

    private BigDecimal accountBalance;

    private String email;

    private String password;

    private String phoneNumber;

    private String altPhoneNumber;

    private String status;

    @CreationTimestamp
    @Column(name = "CREATEDTTM")
    private LocalDateTime createDttm;

    @UpdateTimestamp
    @Column(name = "LASTUPDDTTM")
    private LocalDateTime lastUpdDttm;

}
