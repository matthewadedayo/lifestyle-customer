package com.lifestyle.customer.Service;

import com.lifestyle.customer.Data.*;
import com.lifestyle.customer.Repository.CustomerRepo;
import com.lifestyle.customer.utility.GeneralException;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class CustomerService {

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private GeneralService generalService;

    private final PasswordEncoder bCryptPasswordEncoder;
    private final ModelMapper modelMapper;
    private final BankCalls bankCalls;

    public CustomerService(PasswordEncoder bCryptPasswordEncoder, ModelMapper modelMapper, BankCalls bankCalls) {
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.modelMapper = modelMapper;
        this.bankCalls = bankCalls;
    }

    @Transactional
    public Response createCustomer(CustomerReq request) {
        try {
            boolean customerExist = customerRepo.customerExists(request.getEmail());
            if (customerExist) {
                throw new GeneralException(
                        ResponseCodeAndMessage.ALREADY_EXIST.responseCode,
                        "Customer with " + request.getEmail() + " already registered or phone number "
                                + request.getPhoneNumber() + " already registered"
                );
            }
            String password = bCryptPasswordEncoder.encode(request.getPassword());
            // Create customer
            CustomerResp resp = customerRepo.createCustomer(request.getEmail(), request.getPhoneNumber(), password);
                if (resp != null) {
                    // Update status
                    resp = customerRepo.updateCustomerStatus(resp.getEmail());
                    // Send OTP
                GenerateOtpReq generateOtpRequest = GenerateOtpReq.builder()
                        .recipient(request.getEmail())
                        .channel(DeliveryChannel.EMAIL)
                        .purpose(Purpose.CUSTOMER_ONBOARDING)
                        .build();

                bankCalls.generateOtp(generateOtpRequest);
                return generalService.prepareSuccessResponse(resp);
            }
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.NOT_CREATED.responseCode,
                    ResponseCodeAndMessage.NOT_CREATED.responseMessage
            );
        } catch (Exception ex) {
            log.error("Unexpected error while Creating Customer: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while creating customer"
            );
        }
    }

    @Transactional
    public Response resetPass(String email, String newPassword) {
        try {
            String encodedPassword = bCryptPasswordEncoder.encode(newPassword);

            CustomerResp resp = customerRepo.updatePassword(email, encodedPassword);
            if (resp != null) {
                return generalService.prepareSuccessResponse(resp);
            } else {
                return generalService.prepareFailedResponse( ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        "Customer with email " + email + " not found"
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while updating customer password for {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse( ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
        }
    }

    @Transactional
    public Response getCustomerByMail(String email) {
        try {
            UserDetails resp = customerRepo.getCustomerByEmail(email);
            if (resp != null) {
                return generalService.prepareSuccessResponse(resp);
            } else {
                return generalService.prepareFailedResponse( ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        "Customer with email " + email + " not found"
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while updating customer password for {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse( ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
        }
    }

    public Response getCustomers() {
        try {
            List<CustomerResp> products = customerRepo.getCustomers();

            if (products != null && !products.isEmpty()) {
                return generalService.prepareSuccessResponse(products);
            } else {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while fetching products: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while fetching products"
            );
        }
    }

}


