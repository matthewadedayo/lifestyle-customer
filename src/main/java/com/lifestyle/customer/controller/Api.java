package com.lifestyle.customer.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifestyle.customer.Data.*;
import com.lifestyle.customer.Service.AddressService;
import com.lifestyle.customer.Service.CustomerService;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Objects;

@Slf4j
@CrossOrigin
@RestController
@RequestMapping("/api/v1/customer")
public class Api {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AddressService addressService;

    @Autowired
    private GeneralService generalService;

    @Autowired
    private ObjectMapper objectMapper;



    @PostMapping("/register")
    public ResponseEntity<Response> createCust(@RequestBody CustomerReq custReq) throws JsonProcessingException {
        log.info("Customer Creation Request {}, {}", custReq.getEmail(), custReq.getLastName());

        Response response = customerService.createCustomer(custReq);
        log.info("Customer API Response => {}", objectMapper.writeValueAsString(response));
        if (Objects.equals(response.getResponseCode(), ResponseCodeAndMessage.ALREADY_EXIST.responseCode)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } else if (Objects.equals(response.getResponseCode(), ResponseCodeAndMessage.ERROR_PROCESSING.responseCode)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } else if (Objects.equals(response.getResponseCode(), ResponseCodeAndMessage.NOT_CREATED.responseCode)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        return ResponseEntity.ok(response);
    }


    @PostMapping("/reset-pass")
    public ResponseEntity<Response> updatePass(ResetPassReq request) {
        log.info("Request for sending Otp to Customer email={}", request.getEmail());
        Response response;
        try {
            response = customerService.resetPass(request.getEmail());
        } catch (Exception ex) {
            log.error("Error Sending otp to Customer {}: to update password{}", request.getEmail(), ex.getMessage(), ex);
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while Sending otp to Customer for password Update"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-pass/final")
    public ResponseEntity<Response> updatePassword(ResetPassReqFinal request) {
        log.info("Update password request for email= {},", request.getEmail());
        try {
            Response response = customerService.resetPassword(request.getEmail(), request.getOtp(), request.getNewPassword());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error updating customer password for {}: {}", request.getEmail(), ex.getMessage(), ex);
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @Hidden
    @GetMapping("/auth/{email}")
    public ResponseEntity<Response> getCustomerDetail(@PathVariable String email) {
        log.info("Returning Customer Object Using email={}", email);
        try {
            Response response = customerService.getCustomer(email);
            HttpStatus status;

            if (ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode == response.getResponseCode()) {
                status = HttpStatus.NOT_FOUND;
            } else if (ResponseCodeAndMessage.USER_NOT_ACTIVE.responseCode == response.getResponseCode()) {
                status = HttpStatus.FORBIDDEN;
            } else if (ResponseCodeAndMessage.ERROR_PROCESSING.responseCode == response.getResponseCode()) {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
            } else {
                status = HttpStatus.OK;
            }

            return ResponseEntity.status(status).body(response);

        } catch (Exception ex) {
            log.error("Error retrieving customer details for {}: {}", email, ex.getMessage(), ex);
            throw ex;
        }
    }

    @PostMapping("/validate/reg")
    public ResponseEntity<Response> validateCustomer(@RequestBody ValidateOtpReq req) {
        log.info("Validating Customer Using OTP={}, email={}", req.getOtp(), req.getRecipient());
        try {
            Response response = customerService.validateCustomer(req.getRecipient(), req.getOtp());
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Error Validating Customer Using OTP= {}: {}", req.getOtp(), ex.getMessage(), ex);
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while Validating Customer"
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }




    @GetMapping("/list")
    @Operation(summary = "List Customers", description = "Customer Listings")
    public ResponseEntity<Response> getCustomers() {
        try {
            Response response = customerService.getAllCustomers();
            log.info("Customer API Response" + response.toString());
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @PutMapping("/update")
    @Operation(summary = "Address", description = "Update Customer Address by Id")
    public ResponseEntity<Response> updateCustomer(@RequestBody CustomerUpdateReq req) {
        try {
            Response response = customerService.updateCustomerById(req);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @PostMapping("address/create")
    @Operation(summary = "Create Customer Address", description = "Adds Address to Customer")
    public ResponseEntity<Response> createAddress(@RequestBody AddressReq addressReq) {
        try {
            Response response = addressService.createAddress(addressReq);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Customer Address", description = "Customer and Address by email")
    public ResponseEntity<Response> getCustomerAddress(@PathVariable String email) {
        try {
            Response response = customerService.getCustomerByEmail(email);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @GetMapping("/{custId}")
    @Operation(summary = "Customer Address", description = "Customer and Address by Id")
    public ResponseEntity<Response> getCustomerAddress(@PathVariable Long custId) {
        try {
            Response response = customerService.getCustomerById(custId);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @PutMapping("/address/update")
    @Operation(summary = "Address", description = "Update Customer Address by Id")
    public ResponseEntity<Response> updateCustomerAddress(@RequestBody AddressUpdateReq req) {
        try {
            Response response = addressService.updateCustomerAddressById(req);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }


    @DeleteMapping("/address/delete/{addressId}")
    @Operation(summary = "Delete Address", description = "Delete Customer Address by Id")
    public ResponseEntity<Response> deleteCustomerAddress(@PathVariable("addressId") Long addressId) {
        try {
            Response response = addressService.deleteCustomerAddressById(addressId);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Response errorResp = generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    ex.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResp);
        }
    }

    @PostMapping("/account-validation")
    public Response accountValidation(@Parameter(hidden = true) Principal principal, @Valid @RequestBody AccountValidationDTO accountValidationDTO) {
        customerService.accountValidation(accountValidationDTO, principal.getName());
        return generalService.prepareSuccessResponse("Customer account validation has been initiated successfully");
    }

    @PostMapping("/otp-account-validation")
    public Response otpValidationForVendorAccount(@Parameter(hidden = true) Principal principal, @Valid @RequestBody OtpAccountValidationRequest request) {
        customerService.otpValidationForVendorAccount(principal.getName(), request);
        return generalService.prepareSuccessResponse("OTP sent to customer");
    }


}
