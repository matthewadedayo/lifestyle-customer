package com.lifestyle.customer.Data;

import com.lifestyle.customer.Data.Purpose;
import com.lifestyle.customer.Data.DeliveryChannel;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GenerateOtpReq {
    @NotBlank(message = "Recipient should not be empty")
    private String recipient;
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = "Purpose should not be empty")
    private Purpose purpose;
    @Enumerated(value = EnumType.STRING)
    @NotNull(message = "Channel should not be empty")
    private DeliveryChannel channel;
}
