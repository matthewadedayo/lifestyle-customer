package com.lifestyle.customer.Data;

import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OtpAccountValidationRequest {
    @Pattern(regexp = "^\\d+$", message = "Must contain only digits")
    private String otp;
}
