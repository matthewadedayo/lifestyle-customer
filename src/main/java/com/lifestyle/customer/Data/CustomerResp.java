package com.lifestyle.customer.Data;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lifestyle.customer.Model.Address;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.autoconfigure.amqp.RabbitConnectionDetails;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerResp {
    private Long custId;
    private String lastName;
    private String firstName;
    private String email;
    private String phoneNumber;
    private boolean isActive;
    private boolean isEmailValidated;
    private List<Address> address;

}
