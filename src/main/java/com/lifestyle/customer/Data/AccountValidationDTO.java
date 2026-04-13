package com.lifestyle.customer.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AccountValidationDTO {
    @NotBlank(message = "BVN cannot be blank")
    @Size(min = 11, max = 11, message = "BVN cannot be longer or shorter than 11 characters")
    private String bvn;

    @NotBlank(message = "Account number cannot be blank")
    @Size(min = 10, max = 10, message = "Account number cannot be longer or shorter than 10 characters")
    private String accountNumber;

    //TODO: Ensure to pull out immediately issue is resolved
    private String email;
    private String phone;
}
