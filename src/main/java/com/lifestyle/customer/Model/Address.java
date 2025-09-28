package com.lifestyle.customer.Model;

import com.lifestyle.customer.Data.AddressType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Cust_Address")
public class Address {

    @Id
    @Column(name = "addressId")
    private Long addressId;
    //private Long custId;
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private AddressType addressType;
    private BigDecimal latitude;
    private BigDecimal longitude;
    //@Column(name = "creationDate")
    //private LocalDateTime creationDate;


}