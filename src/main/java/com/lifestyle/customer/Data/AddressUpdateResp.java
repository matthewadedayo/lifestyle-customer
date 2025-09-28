package com.lifestyle.customer.Data;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AddressUpdateResp {

    private Long addressId;
    private Long custId;
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private AddressType addressType;
    private BigDecimal latitude;
    private BigDecimal longitude;

}
