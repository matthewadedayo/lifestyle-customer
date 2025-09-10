package com.lifestyle.customer.Data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResp {
    private Long custId;
    //private String lastName;
    //private String firstName;
    private String email;
    private String phoneNumber;
    private boolean isActive;
    private boolean isEmailValidated;

}
