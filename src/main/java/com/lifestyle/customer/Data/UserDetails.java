package com.lifestyle.customer.Data;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public class UserDetails{
        private String username;
        private String passwordHash;
        private Boolean isActive;
        private String firstName;
        private String lastName;

}
