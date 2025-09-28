package com.lifestyle.customer.Service;




import com.lifestyle.customer.Data.AddressReq;
import com.lifestyle.customer.Data.AddressResp;
import com.lifestyle.customer.Data.AddressUpdateReq;
import com.lifestyle.customer.Data.AddressUpdateResp;
import com.lifestyle.customer.Repository.AddressRepo;
import com.lifestyle.customer.utility.GeneralService;
import com.lifestyle.customer.utility.Response;
import com.lifestyle.customer.utility.ResponseCodeAndMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class AddressService {

    @Autowired
    private AddressRepo addressRepo;

    @Autowired
    private GeneralService generalService;

    @Transactional
    public Response createAddress(AddressReq request) {

          AddressResp addressResp = new AddressResp();
        try {
            addressResp = addressRepo.createAddress(request.getCustId(), request.getStreet(), request.getCity(),
                                                    request.getState(), request.getZipCode(),
                                                    String.valueOf(request.getAddressType()), request.getCountry(),
                                                    request.getLongitude(), request.getLatitude());
            if (addressResp != null) {
                return generalService.prepareSuccessResponse(addressResp);
            } else {
                return generalService.prepareFailedResponse( ResponseCodeAndMessage.NOT_CREATED.responseCode,
                        ResponseCodeAndMessage.NOT_CREATED.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while Creating Address: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(
                    ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while Creating Address"
            );
        }
    }


    public Response updateCustomerAddressById(AddressUpdateReq req) {
        try {
            AddressUpdateResp resp = addressRepo.updateCustomerAddressById(req);

            if (resp != null) {
                return generalService.prepareSuccessResponse(resp);
            } else {
                return generalService.prepareFailedResponse(ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while fetching Address: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while fetching Address"
            );
        }
    }


    public Response deleteCustomerAddressById(Long addressId) {
        try {
            boolean deleted = addressRepo.deleteCustomerAddressById(addressId);

            if (deleted) {
                return generalService.prepareSuccessResponse("Address deleted successfully");
            } else {
                return generalService.prepareFailedResponse(
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseCode,
                        ResponseCodeAndMessage.RECORD_NOT_FOUND.responseMessage
                );
            }
        } catch (Exception ex) {
            log.error("Unexpected error while deleting Address: {}", ex.getMessage(), ex);
            return generalService.prepareFailedResponse(ResponseCodeAndMessage.ERROR_PROCESSING.responseCode,
                    "Unexpected error while deleting Address"
            );
        }
    }


}


