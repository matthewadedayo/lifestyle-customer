package com.lifestyle.customer.Data;

import com.lifestyle.customer.Model.Address;
import lombok.*;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CustomerUpdateReq {

    private Long custId;
    private String lastName;
    private String firstName;
    private String email;
    private String phoneNumber;

}
