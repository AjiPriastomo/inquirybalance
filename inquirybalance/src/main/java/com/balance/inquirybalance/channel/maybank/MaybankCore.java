package com.balance.inquirybalance.channel.maybank;

import com.balance.inquirybalance.helper.ISnapRequest;
import com.balance.inquirybalance.util.HashUtil;
import com.balance.inquirybalance.util.RSAUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class MaybankCore {

    private final RestClient restClient;

    private String clientId = "b69c0744b463b63515b524783a976420";
    private String clientSecret = "ccb674c0b879a4af18ed24783a976420";
    private String privateKey = "MIICWwIBAAKBgG6dX/L+8kyXnmaD6bzJ7i0GqoTbVHPhoLRfkq+WVH7t5WGw2BZRnETgmZ7Ro9JOj386QLEluii/UJcXVNDc3dRrVVE6kmgE0fiJn/ZvxOFiJHuKaWZu28ArA1aR/Wq+4njVT/zOdYwGdBZYqsf7lvRPs7XSNd7uU2PBXQFq+AXzAgMBAAECgYANXFz2kOzba4TqhQx6jTmDnsaB/awZwysSHmktZE8Ydcu7HQ08xObHOwnTMSdEg9C5YWPnAdOWkGU/msXX5JW2pNt14Ahfy++EVNf3RGSguZRIIA06BDMsL4Md4TlcIZYsqc+30IlKO3jr0Wm7UPHZ/gvVIJ8mdhVCh8PI6npgwQJBANX8trHtPzu2vLG518R7VewldhlthsokyRFIRvOaLrnhtP8py+zjkHx8lHF8t6DwQdQLDgQtF10NdcEfu/rkj/sCQQCEVQXJxNuMdaWEdAWw+4Ft0GWsUMuL+AUdHdiARZFM+yE7z/xafAgP4UfgA96YDv6Mi7S52G3h31QpK8kuQWhpAkEAstkH/UgUPJ1rsoNoUkDfPILG5VPEf3klUDt/iaTI/vUlaMqPNUuxfEpHa17YvztvWYFv0o+5Yj2YuLQEUhrsNwJALDG06CiNZgBYUb7ps6ybEhCaFA07nTgshQfVqSkSmJH6DF6umY14p80F0wOX0FKZolh59+MW92s9US6lVoRTmQJATaavYHpIw83cY6fHworLzQxi/eAaBrUmdz+5H2Tps0hXUlUgFQG7fMQgfsuUp3l8ZTAeH4Ra/Gl2YiCdH0AmGA==";
    private String scope = "/apibillerproduct /apitransferintrabank /apitransferinterbankrtol /apitransferinterbankbifast /apitransferrtgs /apibulktransferinterbankrtol /apitransactionhistorylist /apiaccountinquiryintrabank /apiaccountinquiryinterbankrtol /apiaccountinquiryinterbankbifast /apiaccountbalanceinformation /apitransferstatus";
    private String sourceAccountNo = "2001000129";
    private String channelId = "1234";
    private String hmacKey = "J1GjizZVBheCl/eP+o9W8woKsmMAl+M6X+utiNtWWEDkvZsuVfNClIzyxuHvrYReJz4oz6qZKliaGE7vi0J7rA==";
    private String orgId = "D4AD562344";

    private String baseUrl = "https://partner-app.maybank.co.id";
    private String tokenB2bPath = "/api/v1/access-token/b2b";
    private String transactionHistoryListPath = "/snap/inquiry/transactionHistoryList";
    private String inquiryBalancePath = "/api/v1.0/balance-inquiry";

    public String token() throws Exception {

        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put("scope", scope);
        additionalInfo.put("client_id", clientId);
        additionalInfo.put("client_secret", clientSecret);
        additionalInfo.put("product_name","MaybankApiServices");


        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.grantType, "client_credentials");
        body.put("additionalInfo", additionalInfo);

        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = clientId + "|" + timestamp;
        log.info("stringtosign : {}", stringToSign);

        String signature = RSAUtils.sign(stringToSign, privateKey,"SHA256withRSA");

        return restClient.post()
                .uri(baseUrl + tokenB2bPath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(ISnapRequest.Header.X_TIMESTAMP, timestamp)
                .header(ISnapRequest.Header.X_CLIENT_KEY, clientId)
                .header(ISnapRequest.Header.X_SIGNATURE, signature)
                .body(body)
                .retrieve()
                .body(String.class);

    }

    public String balanceInquiry(String token, String accountNo, String patnerReferenceNo) throws Exception {

        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put(ISnapRequest.currency, "IDR");

        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.partnerReferenceNo, patnerReferenceNo);
        body.put(ISnapRequest.accountNo, accountNo);
        body.put(ISnapRequest.balanceTypes, List.of("Cash"));
        body.put(ISnapRequest.additionalInfo, additionalInfo);

        String bodyJson =
                new ObjectMapper().writeValueAsString(body);
        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = "POST:" + baseUrl + inquiryBalancePath + ":" + token + ":" + HashUtil.hexEncodeSha256(bodyJson)
                + ":" + timestamp;

        String signature = HashUtil.hmacSHA512(stringToSign, hmacKey, true);

        return restClient.post()
                .uri(baseUrl + inquiryBalancePath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(ISnapRequest.Header.AUTHORIZATION, "Bearer " + token)
                .header(ISnapRequest.Header.X_TIMESTAMP, timestamp)
                .header(ISnapRequest.Header.X_SIGNATURE, signature)
                .header(ISnapRequest.Header.X_PARTNER_ID, clientId)
                .header(ISnapRequest.Header.X_EXTERNAL_ID, String.valueOf(System.currentTimeMillis()))
                .header(ISnapRequest.Header.CHANNEL_ID, channelId)
                .body(body)
                .retrieve()
                .body(String.class);

    }

    public String bankStatement(String token, String accountNo, Date fromDate, Date toDate, String partnerReferenceNo) throws Exception {

        String fromDateTime = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", fromDate);
        String toDateTime = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", toDate);

        Map<String, Object> additionalInfo = new HashMap<>();
        additionalInfo.put(ISnapRequest.accountNo, accountNo);
        additionalInfo.put(ISnapRequest.orgId, orgId);


        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.partnerReferenceNo, partnerReferenceNo);
        body.put(ISnapRequest.fromDateTime, fromDateTime);
        body.put(ISnapRequest.toDateTime, toDateTime);
        body.put(ISnapRequest.pageSize, "10");
        body.put(ISnapRequest.pageNumber, "0");

        body.put(ISnapRequest.additionalInfo, additionalInfo);


        String bodyJson =
                new ObjectMapper().writeValueAsString(body);
        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = "POST:" + baseUrl + transactionHistoryListPath + ":" + token + ":" + HashUtil.hexEncodeSha256(bodyJson)
                + ":" + timestamp;

        String signature = HashUtil.hmacSHA512(stringToSign, hmacKey, true);

        return restClient.post()
                .uri(baseUrl + transactionHistoryListPath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(ISnapRequest.Header.AUTHORIZATION, "Bearer " + token)
                .header(ISnapRequest.Header.X_TIMESTAMP, timestamp)
                .header(ISnapRequest.Header.X_SIGNATURE, signature)
                .header(ISnapRequest.Header.X_PARTNER_ID, clientId)
                .header(ISnapRequest.Header.X_EXTERNAL_ID, String.valueOf(System.currentTimeMillis()))
                .header(ISnapRequest.Header.CHANNEL_ID, channelId)
                .body(body)
                .retrieve()
                .body(String.class);

    }


    public static String curDate(String format, Date date) {
        DateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(date);
    }

}
