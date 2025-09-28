package com.lifestyle.customer.Data;

import lombok.*;


import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ValidateOtpReq {
    @NotBlank(message = "Recipient should not be empty")
    private String recipient;
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = "Purpose should not be empty")
    private Purpose purpose;
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = "Channel should not be empty")
    private DeliveryChannel channel;
    @NotBlank(message = "Otp should not be empty")
    private String otp;
}
