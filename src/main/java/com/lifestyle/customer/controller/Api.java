package com.lifestyle.customer.controller;

import com.lifestyle.customer.Data.CustomerReq;
import com.lifestyle.customer.Data.CustomerResp;
import com.lifestyle.customer.Service.CustomerService;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import io.swagger.v3.oas.annotations.Operation;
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


    @PostMapping("/register")
    public ResponseEntity<Response> createCust(@RequestBody CustomerReq custReq) {
         log.info("Customer Creation Request" + custReq.toString());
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

    @PostMapping("/reset-pass")
    public ResponseEntity<Response> updatePassword(
            @RequestParam String email,
            @RequestParam String newPassword) {
        log.info("Update password request for email={}", email);
        try {
            Response response = customerService.resetPass(email, newPassword);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error updating customer password for {}: {}", email, ex.getMessage(), ex);
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @GetMapping("/validate/{email}")
    public ResponseEntity<Response> validateVendor(@PathVariable String email) {
        log.info("Validating Customer Using email={}", email);
        try {
            Response response = customerService.getCustomerByMail(email);
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Error updating customer password for {}: {}", email, ex.getMessage(), ex);
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @GetMapping("/list")
    @Operation(summary = "List Customers", description = "Customer Listings")
    public ResponseEntity<Response> getCustomers() {
        try {
            Response response = customerService.getCustomers();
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
