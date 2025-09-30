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
            log.info("Customer Email Exist:::{}", customerExist);

            if (customerExist) {
                throw new GeneralException(
                        ResponseCodeAndMessage.ALREADY_EXIST.responseCode,
                        "Customer with Email " + request.getEmail() + " already registered"
                );
            }

            boolean phoneExist = customerRepo.phoneExists(request.getPhoneNumber());
            log.info("Customer phoneNumber Exist:::{}", phoneExist);
            if (phoneExist) {
                throw new GeneralException(
                        ResponseCodeAndMessage.ALREADY_EXIST.responseCode,
                        "Customer with Phone Number " + request.getPhoneNumber() + " already registered"
                );
            }
            String password = bCryptPasswordEncoder.encode(request.getPassword());
            CustomerResp resp = customerRepo.createCustomer(request.getEmail(), request.getPhoneNumber(),
                             password, request.getFirstName(), request.getLastName() );
            if (resp != null) {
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
                    ResponseCodeAndMessage.NOT_CREATED.responseMessage );
        } catch (GeneralException ge) {
            log.info("Business validation failed: {}", ge.getMessage());

            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ALREADY_EXIST.responseCode,
                    ge.getMessage()
            );
        } catch (Exception ex) {
            log.error("Unexpected error while Creating Customer: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while creating customer"
            );
        }
    }


    @Transactional
    public Response resetPass(String email) {
        Response resp = null;
        try {
            GenerateOtpReq generateOtpRequest = GenerateOtpReq.builder()
                    .recipient(email)
                    .channel(DeliveryChannel.EMAIL)
                    .purpose(Purpose.CUSTOMER_ONBOARDING)
                    .build();
            resp = bankCalls.generateOtp(generateOtpRequest);
            if (resp == null) {
                // Bank call failed or returned bad request
                return generalService.prepareFailedResponse(ResponseCodeAndMessage.OTP_ERROR.responseCode,
                        "Invalid OTP"
                );
            }
            if (resp.getResponseCode() == 200  && resp.getData() != null) {
                return generalService.prepareFailedResponse(200,"otp generated successfully");
            } else {
                return generalService.prepareFailedResponse( ResponseCodeAndMessage.NOT_CREATED.responseCode,
                        "Customer with email " + email + " Otp Not Sent"
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error Sending Otp to {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse( ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error Sending Otp to Customer for Updating Password"
            );
        }
    }

    public Response resetPassword(String email, String otp, String newPassword) {
        try {
            // Validate OTP First
            ValidateOtpReq validateOtpReq = ValidateOtpReq.builder()
                    .recipient(email)
                    .otp(otp)
                    .channel(DeliveryChannel.EMAIL)
                    .purpose(Purpose.CUSTOMER_ONBOARDING)
                    .build();

            ValidateOtpResp otpResp = bankCalls.validateOtp(validateOtpReq);
            if (otpResp == null) {
                // Bank call failed or returned bad request
                return generalService.prepareFailedResponse(ResponseCodeAndMessage.OTP_ERROR.responseCode,
                        "Invalid OTP"
                );
            }
            if (otpResp.getResponseCode() == 200 && "OTP validated successful".equalsIgnoreCase(otpResp.getData())) {

                String encodedPassword = bCryptPasswordEncoder.encode(newPassword);
                CustomerResp resp = customerRepo.updatePassword(email, encodedPassword);
                if (resp != null) {
                    return generalService.prepareSuccessResponse("Password Changed Successfully");
                } else {
                    return generalService.prepareFailedResponse(ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                            "Customer with email " + email + " not found"
                    );
                }
            }
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.AUTHENTICATION_ERROR.responseCode,
                    "Invalid or expired OTP");
        } catch (Exception ex) {
            log.error("Unexpected error while updating customer password for {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while updating password"
            );
        }
    }


    @Transactional
    public Response getCustomer(String email) {
        try {
            UserDetails resp = customerRepo.getCustomerAsUser(email);
            if (resp == null) {
                throw new GeneralException(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        "Customer with email " + email + " not found"
                );
            }
            if (!resp.getIsActive()) {
                throw new GeneralException(
                        ResponseCodeAndMessage.USER_NOT_ACTIVE.responseCode,
                        "User not active and email not verified"
                );

            }
            return generalService.prepareSuccessResponse(resp);

        } catch (Exception ex) {
            log.error("Unexpected error while retrieving customer {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while retrieving customer"
            );
        }
    }


    @Transactional
    public Response validateCustomer(String email, String otp) {
        try {
            boolean customerExist = customerRepo.customerExists(email);
            log.info("customer Exist:::{}", customerExist);

            if (!customerExist) {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        "Customer with email " + email + " not found"
                );
            }

            // Build OTP request
            ValidateOtpReq validateOtpReq = ValidateOtpReq.builder()
                    .recipient(email)
                    .otp(otp)
                    .channel(DeliveryChannel.EMAIL)
                    .purpose(Purpose.CUSTOMER_ONBOARDING)
                    .build();

            ValidateOtpResp otpResp = bankCalls.validateOtp(validateOtpReq);
            if (otpResp == null) {
                // Bank call failed or returned bad request
                return generalService.prepareFailedResponse(ResponseCodeAndMessage.OTP_ERROR.responseCode,
                        "Invalid OTP"
                );
            }
            if (otpResp.getResponseCode() == 200 && "OTP validated successful".equalsIgnoreCase(otpResp.getData())) {
                CustomerResp resp = customerRepo.updateCustomerStatus(email);
                if (resp != null && resp.isActive()) {
                    return generalService.prepareSuccessResponse(true);
                }
            }
            return generalService.prepareSuccessResponse(false);
        } catch (Exception ex) {
            log.error("Unexpected error while validating OTP for {}: {}", email, ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while validating OTP"
            );
        }
    }



    public Response getAllCustomers() {
        try {
            List<CustomerResp> customers = customerRepo.getAllCustomer();

            if (customers != null && !customers.isEmpty()) {
                return generalService.prepareSuccessResponse(customers);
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

    public Response getCustomerByEmail(String email) {
        try {
            CustomerResp customer = customerRepo.getCustomerByEmail(email);

            if (customer != null) {
                return generalService.prepareSuccessResponse(customer);
            } else {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while fetching Customer by Email: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while fetching Customer by Email"
            );
        }
    }

    public Response getCustomerById(Long custId) {
        try {
            CustomerResp customer = customerRepo.getCustomerById(custId);

            if (customer != null) {
                return generalService.prepareSuccessResponse(customer);
            } else {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while fetching Customer by Id: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while fetching Customer by Id"
            );
        }
    }

    public Response updateCustomerById(CustomerUpdateReq req) {
        try {
            CustomerUpdateResp resp = customerRepo.updateCustomerById(req);

            if (resp != null) {
                return generalService.prepareSuccessResponse(resp);
            } else {
                return generalService.prepareFailedResponse(ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while fetching Customer For Update: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while fetching Customer For Update"
            );
        }
    }

}


