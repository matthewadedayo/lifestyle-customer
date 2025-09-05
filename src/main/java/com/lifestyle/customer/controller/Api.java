package com.lifestyle.customer.controller;

import com.lifestyle.customer.Data.CustomerReq;
import com.lifestyle.customer.Data.CustomerResp;
import com.lifestyle.customer.Service.CustomerService;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/customer")
public class Api {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private GeneralService generalService;


    @PostMapping("/create")
    public ResponseEntity<Response> createCust(@RequestBody CustomerReq custReq) {
        try {
            Response response = customerService.createCustomer(custReq);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }


}
