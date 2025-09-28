package com.lifestyle.customer.utility;

import com.lifestyle.customer.utility.ResponseCodeAndMessage;

//public class GeneralException extends RuntimeException {
//
//    public GeneralException(int responseCode, String responseMessage) {
//        super(String.valueOf(responseCode), new Throwable(responseMessage));
//    }
//
//    public GeneralException(ResponseCodeAndMessage codeAndMessage) {
//        super(String.valueOf(codeAndMessage.responseCode), new Throwable(codeAndMessage.responseMessage));
//   }
//
//}

public class GeneralException extends RuntimeException {
    private final int responseCode;

    public GeneralException(int responseCode, String responseMessage) {
        super(responseMessage); // ✅ keep custom message
        this.responseCode = responseCode;
    }

    public GeneralException(ResponseCodeAndMessage codeAndMessage) {
        super(codeAndMessage.responseMessage); // ✅ keep custom message
        this.responseCode = codeAndMessage.responseCode;
    }

    public int getResponseCode() {
        return responseCode;
    }
}

