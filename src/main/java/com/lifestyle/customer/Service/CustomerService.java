package com.lifestyle.customer.Service;

import com.lifestyle.customer.Data.CustomerResp;
import com.lifestyle.customer.Repository.CustomerRepo;
import com.lifestyle.customer.Data.CustomerReq;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class CustomerService {

    @Autowired
    private CustomerRepo customerRepo;

    @Autowired
    private GeneralService generalService;

    @Transactional
    public Response createCustomer(CustomerReq request) {
        try {
            Long generatedId = customerRepo.createCustomer(request.getPhone(), request.getEmail());

            if (generatedId != null && generatedId > 0) {
                CustomerResp resp = new CustomerResp();
                resp.setId(generatedId);
                return generalService.prepareSuccessResponse(resp);
            } else {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.NOT_CREATED.responseCode,
                        ResponseCodeAndMessage.NOT_CREATED.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while Creating Customer: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while creating customer"
            );
        }
    }


}


