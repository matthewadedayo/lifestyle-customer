package com.lifestyle.customer.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.*;
import lombok.*;


@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
 public class CustomerReq {
//    @NotBlank(message = "First name cannot be blank")
//    @JsonAlias({ "first_name" })
//    private String firstName;
//
//    @NotBlank(message = "Last name cannot be blank")
//    @JsonAlias({ "last_name" })
//    private String lastName;

    @Email
    @NotBlank(message = "Email cannot be blank")
    private String email;

    @NotBlank(message = "Phone number cannot be blank")
    @Pattern(regexp = "^?\\d{11}$", message = "Phone number should not be more than eleven digits")
    private String phoneNumber;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 6)
    @Pattern(regexp = "^(?=.[a-z])(?=.[A-Z])(?=.\\d)(?=.[^\\w\\s])\\S+$",
            message = "Must include uppercase, lowercase, digit and symbol; no spaces"
    )
    private String password;

}
