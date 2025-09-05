package com.lifestyle.customer.utility;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Response {
    private int responseCode;
    private String responseMessage;
    private Object data;
}
