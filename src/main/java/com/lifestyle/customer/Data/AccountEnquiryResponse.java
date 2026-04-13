package com.lifestyle.customer.Data;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AccountEnquiryResponse {
    @JsonProperty(value = "acct_crncy_code")
    private String currency;
    @JsonProperty(value = "acct_name")
    private String accountName;
    @JsonProperty(value = "foracid")
    private String accountNumber;
    private BigDecimal balance;
    @JsonProperty(value = "acct_type_desc")
    private String accountType;
    @JsonProperty(value = "bvn_id")
    private String bvnId;
    private String phone;
    private String email;
}
