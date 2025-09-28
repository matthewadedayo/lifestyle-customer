package com.lifestyle.customer.Data;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class ResetPassReqFinal {

    private String email;
    private String otp;
    private String newPassword;
}
