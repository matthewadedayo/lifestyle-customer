package com.lifestyle.customer.Data;


    import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

    // DTO for token validation response
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class TokenValidationResp {
        private boolean valid;
        private String username;
        private List<String>roles;
}
