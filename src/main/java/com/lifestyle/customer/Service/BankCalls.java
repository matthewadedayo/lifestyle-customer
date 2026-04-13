package com.lifestyle.customer.Service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lifestyle.customer.Data.*;
import com.lifestyle.customer.utility.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankCalls {
    private final RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${lifestyle-generate-otp-url}")
    private String serviceGenerateOtpUrl;

    @Value("${lifestyle-validate-otp-url}")
    private String serviceValidateOtpUrl;

    @Value("${lifestyle-account-enquiry-url}")
    private String bankAccountEnquiryUrl;

    public Response generateOtp(GenerateOtpReq otpRequest) throws JsonProcessingException {
        Response response = postRequest(serviceGenerateOtpUrl, otpRequest, Response.class, "lifestyle otp service");
        log.info("otp:::" + objectMapper.writeValueAsString(response));
        return response;
    }

    public AccountEnquiryResponse accountEnquiry(AccountEnquiryRequest enquiryRequest){ //step 2A: Account enquiry
        Response response = postRequest(bankAccountEnquiryUrl, enquiryRequest, Response.class, "lifestyle account service");
        assert response != null;
        return objectMapper.convertValue(response.getData(), AccountEnquiryResponse.class);
    }

    public Response validateOtp(ValidateOtpRequest request){
        return postRequest(serviceValidateOtpUrl, request, Response.class, "lifestyle otp service");
    }

    public void verifyBvnOrNinWithAcctNo(){ //step 3A: validate bvn with account number

    }

    public void openAccount(){ //step 2B: validate bvn with account number

    }

    public void uploadMandate(){ //step 3B: validate bvn with account number

    }

    public ValidateOtpResp validateOtp(ValidateOtpReq request){
        return postRequest(serviceValidateOtpUrl, request, ValidateOtpResp.class, "lifestyle otp service");
    }

    private HttpHeaders buildDefaultHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setCacheControl(CacheControl.noCache());
        return headers;
    }

    // 🔹 Common helper to wrap entity
    private <T> HttpEntity<T> buildHttpEntity(T body) {
        return new HttpEntity<>(body, buildDefaultHeaders());
    }

    // 🔹 Generic method to call POST APIs with error handling
    private <T, R> R postRequest(String url, T request, Class<R> responseType, String contextMessage) {
        try {
            HttpEntity<T> entity = buildHttpEntity(request);

            ResponseEntity<R> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    responseType
            );

            log.info("Status: {}", response.getStatusCode());
            log.info("Response: {}", response.getBody());

            return response.getBody();
        } catch (Exception e) {
            log.error("Error calling {}: {}", contextMessage, e.getLocalizedMessage());
            return null;
        }
     }
}
