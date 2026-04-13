package com.lifestyle.customer.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.lifestyle.customer.Data.*;
import com.lifestyle.customer.Model.Customer;
import com.lifestyle.customer.Model.CustomerAccount;
import com.lifestyle.customer.Repository.CustomerAccountRepository;
import com.lifestyle.customer.Repository.CustomerRepo;
import com.lifestyle.customer.Repository.CustomerRepository;
import com.lifestyle.customer.enums.AccountValidationStatus;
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

    @Autowired private CustomerAccountRepository customerAccountRepository;
    @Autowired private CustomerRepository customerRepository;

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
            log.error("Error retrieving customer details @ Service layer: {}", ex.getMessage());
            throw ex;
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

    public void accountValidation(AccountValidationDTO accountValidationDTO, String cusEmail) {
        Customer customer = customerRepository.findByEmail(cusEmail);

        if(customer == null){
            throw new GeneralException(ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode, "Customer with " + cusEmail + " not found");
        }

        if (!customer.isActive()) {
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Customer with " + cusEmail + " is not active");
        }

        CustomerAccount account = customerAccountRepository.findByAccountNumber(accountValidationDTO.getAccountNumber());
        if (account != null) {
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Account is already validated");
        }

        log.info("About to call Account enquiry from bank for acct:  {}", accountValidationDTO.getAccountNumber());

        AccountEnquiryResponse accountResponse =
                bankCalls.accountEnquiry(new AccountEnquiryRequest(accountValidationDTO.getAccountNumber()));

        if (accountResponse == null || accountResponse.getBvnId() == null) {
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode,
                    "Response from bank acct enquiry is null");
        }

        log.info("About to call BVN details from bank for acct:  {}", accountValidationDTO.getAccountNumber());

        if (accountValidationDTO.getBvn().equals(accountResponse.getBvnId())) {

            String vendorBvnRegisteredEmail = accountResponse.getEmail();
            String vendorPhone = accountResponse.getPhone();

            //TODO: Ensure to pull out immediately issue is resolved
            vendorBvnRegisteredEmail = accountValidationDTO.getEmail(); vendorPhone = accountValidationDTO.getPhone();

            GenerateOtpReq generateOtpRequest = GenerateOtpReq.builder()
                    .recipient(vendorBvnRegisteredEmail.concat("|").concat(vendorPhone))
                    .channel(DeliveryChannel.BOTH)
                    .purpose(Purpose.CUSTOMER_ACCOUNT_VALIDATION)
                    .build();

            try {
                bankCalls.generateOtp(generateOtpRequest);

            }catch (JsonProcessingException e){
                throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Unable to call the OTP service for OTP");
            }
            customerAccountRepository.save(CustomerAccount.builder()
                    .accountNumber(accountValidationDTO.getAccountNumber())
                    .accountValidationStatus(AccountValidationStatus.IN_PROGRESS)
                    .customerId(customer.getCustID())
                    .build()
            );

        }
        else{
            log.info("Vendor account validation failed for:  {}. BVNs did not match",
                    accountValidationDTO.getAccountNumber());
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode,"BVNs did not match");
        }
    }

    public void otpValidationForVendorAccount(String email, OtpAccountValidationRequest request) {
        Customer customer = customerRepository.findByEmail(email);

        if(customer == null){
            throw new GeneralException(ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode, "Customer with " + email + " not found");
        }


        if (!customer.isActive()) {
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Customer with " + email + " is not active");
        }

        if (!customer.isEmailValidated()) {
            throw new GeneralException(ResponseCodeAndMessage.AUTHENTICATION_ERROR.responseCode, "Email has not been validated");
        }

        CustomerAccount customerAccount = customerAccountRepository.findByVendorId(customer.getCustID());
        if (customerAccount == null) {
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Customer's account has not been validated");
        }

        ValidateOtpRequest vr = ValidateOtpRequest.builder()
                .otp(request.getOtp())
                .channel(DeliveryChannel.EMAIL)
                .purpose(Purpose.CUSTOMER_ACCOUNT_VALIDATION)
                .recipient(email).build();

        Response response = bankCalls.validateOtp(vr);
        if (response != null && response.getResponseCode() == 200
                && "OTP validated successful".equalsIgnoreCase((String) response.getData())) {
            customerAccount.setAccountValidationStatus(AccountValidationStatus.VALIDATED);
            customerAccountRepository.save(customerAccount);

            //update customer
            customer.setAccountValidated(true);
            customerRepository.save(customer);

        } else {
            customerAccount.setAccountValidationStatus(AccountValidationStatus.FAILED);
            customerAccountRepository.save(customerAccount);
            throw new GeneralException(ResponseCodeAndMessage.BAD_REQUEST.responseCode, "Invalid OTP for customer account validation");
        }

    }


}


