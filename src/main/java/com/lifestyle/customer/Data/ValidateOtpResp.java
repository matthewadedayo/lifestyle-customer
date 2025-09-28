package com.lifestyle.customer.Data;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
public class ValidateOtpResp {

    private int responseCode;
    private String responseMessage;
    private String data;
}
