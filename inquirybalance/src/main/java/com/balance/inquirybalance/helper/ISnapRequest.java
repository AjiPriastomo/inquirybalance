package com.balance.inquirybalance.helper;

public interface ISnapRequest {

    String partnerId = "partnerId";
    String grantType = "grantType";
    String expiresIn = "expiresIn";
    String tokenType = "tokenType";
    String accessToken = "accessToken";

    String responseCode = "responseCode";
    String responseMessage = "responseMessage";

    String accountNo = "accountNo";
    String fromDateTime = "fromDateTime";
    String toDateTime = "toDateTime";
    String orgId = "orgId";
    String additionalInfo = "additionalInfo";
    String partnerReferenceNo = "partnerReferenceNo";
    String pageSize = "pageSize";
    String pageNumber = "pageNumber";
    String currency = "currency";
    String balanceTypes = "balanceTypes";

    static interface Header {
        String CONTENT_TYPE = "Content-type";
        String X_TIMESTAMP = "X-TIMESTAMP";
        String X_SIGNATURE = "X-SIGNATURE";
        String X_PARTNER_ID = "X-PARTNER-ID";
        String X_EXTERNAL_ID = "X-EXTERNAL-ID";
        String CHANNEL_ID = "CHANNEL-ID";
        String AUTHORIZATION = "Authorization";
        String X_CLIENT_KEY = "X-CLIENT-KEY";
    }

}
