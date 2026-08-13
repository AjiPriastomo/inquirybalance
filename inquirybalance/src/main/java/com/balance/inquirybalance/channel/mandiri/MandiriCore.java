package com.balance.inquirybalance.channel.mandiri;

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
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@RequiredArgsConstructor
public class MandiriCore {

    private static final AtomicInteger EXTERNAL_ID_SEQUENCE = new AtomicInteger(
            (int) (System.currentTimeMillis() % 900_000_000)
    );

    private final RestClient restClient;

    ObjectMapper mapper = new ObjectMapper();

    private String patnerId = "SANDBOX";
    private String clientId = "1f131f46-e18a-4196-bb03-692f79bb9849";
    private String clientSecret = "58ebfd3c-1813-4821-b54e-5df246bd5230";
    private String privateKey = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCjmtlg2gzpJ6HO1PvH76+F1oZz1VMAf4SVOTnEZNASn0PxjTKL05K+LSSy37nPQJe6FbWqDJVdjZzIIBL2YwxUmm5BZagdJbZ87Ayw76lTSitUE4RaNPyUhBKAEMvRaFIboZ9rCRTipiQOdo640i/Bw6jvvE+RhnUf8qN6IIUn1y8IW3kjUpcdoMyDIW1uciW7usMIbkiiA3XmYgCxe6Dbmp262Q6h2N+9F70jR2sszZC59b3D32EKR79Chci1I14Yp2IxeIeRIfX//G8GU/mYxGjjX5Eqjg2pA//mOQPhFNsJH8Q508Y9kyTzIdwCls5uCdkl9vwFMjUO277GUrp3AgMBAAECggEADQ4GqYVMwXARp8zz+FzGX0IigWy0zlXekP+7fdHjjpDZ3ZT8Qw8TZwx4ILPcgk6vrMAdul99rbTmnUt95944dinKgXpoo0bGnIpDavz8wHIrKe7SwVX4D6vIRCLS+Lc/0gegDmzvlzRVrTfFpLbU67u+p76ZhM27W9zDMbQVm/udfG1q4rnuT5Dw1hU0ljEU6jH9IGloJB+4YRah6QTOQrXnA9P9vCMC8/J7DtEOeSuARFPP0C23cNDAdurxTRJRsnec+9StZplo2q12HNB1p09v2msSnhAyk3F7kv8S34SiSUBngEJQ/4DWNa8WhsfjfKwPYzh3EZBJSl1PjqeOrQKBgQDcDzoLZv/23Q9UEfXC++f1vcr7Nb7mapl++mauPtndB5d2q5MJ6xQtHqpnC9E51gMgrm4023X9PmCH05etb7+TX96pCcMXerPVbkNy7/JIedIUuxcgX1yF56aXraukGmaB9rxJyo6wlA+CDHRctsSI5SnAv+fhOCK4/4HxKYTF1QKBgQC+UzvABMhCI96TiVOtN+LDRzMZh89MaAf12q0en6I3YY1WBNJdHezC7BgoYSFkUAMUVwLdeYgT2saG064W9mXuwwAEpLoZ/XkxYV2ykifnhNzICUyf1LlRuo65+Tlmy96mU0p/9VY0okC1A0Bxq073ZxIr3kU7jJiuxJgymrfpGwKBgQC6TbnahW0W1rhveHUUiqgrCG+cljf0YzNoqR3dTyCrXA4DTebCct82A8xISVztFh63wHVVEqelqvWWiLDVCNKsNnIPslAUxLETdLJt0G7SpTASlQJTSejPBPupVkMGP8OhK/7kijSbkf4/H8Qz6hghvcHHibEKn7fl34tnXLsnsQKBgC6ynWZvxfL0ehgZCb7mh20Cezc4a1SD8fAQx4lMAbE07ki8xiCyxvTMmODPdDH4r8i90KYmu4yjkTJjncNkkX4Tul1pTYAzARlsmmDGG6RipQkvvu04dH/pFjvrOnpOa0LEDPN4br5bUSUYtycssSNi1sKMts/1n0DCW9WOwLEhAoGBAMykTSCl8ETmPFfWEkrNaQt1FvQE0vFPYZuIcZY8oGOFFfi7YS+oJzO4yr/rN/fHy29swrBP3MXW2OWKDm4bX7bgnXkyl5ljJKOJltimu9sWsdjy3gy4UiSTEGDwj+uCUoaRsr8MKVMiBEsVRFxG94cPFAQ7r9I3xNnHHI00bGpI";

    private String baseUrl = "https://sandbox.bankmandiri.co.id";
    private String tokenB2bPath = "/openapi/auth/v2.0/access-token/b2b";
    private String inquiryBalancePath = "/openapi/customers/v2.1/balance-inquiry";
    private String bankStatementPath = "/openapi/transactions/v2.1/bank-statement";

    public String token() throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.grantType, "client_credentials");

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

    public String balanceInquiry(String token, String accountNo) throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.accountNo, accountNo);
        String bodyJson =
                new ObjectMapper().writeValueAsString(body);
        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = "POST:" + inquiryBalancePath + ":" + token + ":" + HashUtil.hexEncodeSha256(bodyJson)
                + ":" + timestamp;

        String signature = HashUtil.hmacSHA512(stringToSign, clientSecret, true);

        return restClient.post()
                .uri(baseUrl + inquiryBalancePath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(ISnapRequest.Header.AUTHORIZATION, "Bearer " + token)
                .header(ISnapRequest.Header.X_TIMESTAMP, timestamp)
                .header(ISnapRequest.Header.X_SIGNATURE, signature)
                .header(ISnapRequest.Header.X_PARTNER_ID, patnerId)
                .header(ISnapRequest.Header.X_EXTERNAL_ID, "20000112")
                .header(ISnapRequest.Header.CHANNEL_ID, "12345")
                .body(body)
                .retrieve()
                .body(String.class);

    }

    public String bankStatement(String token, String accountNo, Date fromDate, Date toDate) throws Exception {

        String fromDateTime = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", fromDate);
        String toDateTime = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", toDate);

        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.accountNo, accountNo);
        body.put(ISnapRequest.fromDateTime, fromDateTime);
        body.put(ISnapRequest.toDateTime, toDateTime);

        String bodyJson =
                new ObjectMapper().writeValueAsString(body);
        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = "POST:" + bankStatementPath + ":" + token + ":" + HashUtil.hexEncodeSha256(bodyJson)
                + ":" + timestamp;

        String signature = HashUtil.hmacSHA512(stringToSign, clientSecret, true);

        return restClient.post()
                .uri(baseUrl + bankStatementPath)
                .contentType(MediaType.APPLICATION_JSON)
                .header(ISnapRequest.Header.AUTHORIZATION, "Bearer " + token)
                .header(ISnapRequest.Header.X_TIMESTAMP, timestamp)
                .header(ISnapRequest.Header.X_SIGNATURE, signature)
                .header(ISnapRequest.Header.X_PARTNER_ID, patnerId)
                .header(ISnapRequest.Header.X_EXTERNAL_ID, "20000113")
                .header(ISnapRequest.Header.CHANNEL_ID, "12345")
                .body(body)
                .retrieve()
                .body(String.class);

    }

    public static String curDate(String format, Date date) {
        DateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(date);
    }

    private static String generateExternalId() {
        return String.valueOf(EXTERNAL_ID_SEQUENCE.updateAndGet(current ->
                current >= 999_999_999 ? 100_000_000 : current + 1
        ));
    }

}
