package com.lifestyle.customer.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity
@Table(name = "Customer")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Customer {

    @Id
    @Column(name = "custID")
    private Long custID;
    private String email;
    private String phoneNumber;
    private boolean isActive;
    private boolean isFirstLogon;
    private boolean isEmailValidated;
    private boolean isAccountValidated;
    @Column(name = "creationDate")
    private LocalDateTime creationDate;


}