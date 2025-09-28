package com.lifestyle.customer.Data;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CustomerUpdateResp {

        private Long custId;
        private String lastName;
        private String firstName;
        private String email;
        private String phoneNumber;
        private boolean isActive;
        private boolean isEmailValidated;
}
