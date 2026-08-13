package com.balance.inquirybalance.channel.bri;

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
public class BriCore {

    private static final AtomicInteger EXTERNAL_ID_SEQUENCE = new AtomicInteger(
            (int) (System.currentTimeMillis() % 900_000_000)
    );

    private final RestClient restClient;

    private String patnerId = "12345";
    private String clientId = "toQNA3fSbRfmgBHMndSI63EJJa65y6ZT";
    private String clientSecret = "4BIgbbAMZxGeNbPo";
    private String privateKey = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAHjoKmV8b4EPrbk8h/G/48NaF64DkuHWb+Ts5WkcM8UsblBZiYp+18O4MpYyhcoRREbVptwsTIpTYCgnUeTKTR03McFArQtK4Nu0UURBvbLp6E0C6ifbKRS3m3wW1bAx8vxEVK2GSMtEn38ZPTDubxc9tnoirXe0lJl7KTsbV/J1tXSFjP5r9v86WV6S4302ZEeCdAUubGP4FPkOTZv3CfzKxZc0bsLq3srrxAHlr0/vkt4OY607aMGjWt4OODBvSEM4xJ8nXTq+Om5vnlxS5qEmliPOESkcxc41M5pp3JVoBY1vzZLiY/I1ekHb3+tUt1wzVmRpMljEjAIFD/UNYvUCAwEAAQKCAQBf84/B3pD3EaRCvyD739c3b0YfmUJ166H9QWuGkRUcw3gAWC5pNOSytHmg7RN0G2Pd+yxiyt0rYaOL+jhpo4qzRtw7i8JIlfIBKgbcbnfHhw4OH+QIIUtm35eLUOvg2qMFRI0W8NzQQ/N4AGWpcW/EN/uaze5wc2UCsNU1zStshJmQyPp5QlzgO7k2vjk4tzK//pDWGBgNYKbqNqSGMr2WRGYGhrifrCfqgaGnocWfwX2K+APkEOw6Elpr6z4dkCvPjK16aZF8INs9XVAv7OQLtKPRMtlaovlwdRgX6AbHGpwZyWoF7P1Ri3IqAXaTIs0aMR+dC06Zp3btW6sEq3B5AoGBAL5oKQbsFDgXvVamM3ATTjbe0s0R4bGsKZiCx2E1bGP6MV5GmigARODs6/V19eV4VxTJXke7MZGCs2iBClRwB+Uvefr4Ymqk60yDFxSUiiL0oJaFVQync+EqSsgNu5ItEHQ3byWYI/L0tmSexO71XoXsv7VeQkX3RKHenlF5v1DDAoGBAKKO2rEAVV9h6Jns/kI1HC/u22BTDN5yBul7om6bQFraprsz/dXp5MVCabXo+kQy5U0GTDwiw3Z2R2QQLrE8mP7OC6WJjmarloInMjyEPMn4p9Njuo7XL2AM/Z+hbpNCZ8Fu3Jj65XzH8Jwm2Nc+oBCC4hUi4gZvExfhaY7DzkHnAoGBAIjCh7VRG7SuWHBEL+3v7925be+dSF41KitAw7QuiwvESHFOhKr2hoKHqXNEprmLFgD4IZ+j9JZvKi2FgcXkMceLsjFw9j9i9R6fiZRenFk/G5kBa3ULUVAI8G2Ab5kuhQL0TgDSpf97hQYAg7KeyqWmxoueiDt4vvME0vHyYFfBAoGAaD3HS331QScd66coHPjFzI8VKp3XQMZKXGsl7FuuVxSjmqRqgERuqXg/JaHy6szgchY5yM5aHZsXiLk/1/QOAEfM/ChLotchuvC7rEb4XGQR6uKm/XZMMQHjmfwBVnlc45Pd7lPl2bC1QM1AfDbymeP0aq1l185epg+sixpRJ70CgYBhPKgsLSRcmdgZpZ8rz533eVsSYyeWHtbFh5rw6qRFPYFVz01VW8rjHsPSRVKZdghTRHcZLwwlQX4eHgjAiIxBC1bnx3Hw0YVOIxbzW/m1ejd1iM4HFHoNlTNQGxhjql17yqQXv8BuuOHEYq0kI9f8XmdPO3in4KgydxN3t3Ueqg==";

    private String baseUrl = "https://sandbox.partner.api.bri.co.id";
    private String tokenB2bPath = "/snap/v1.0/access-token/b2b";
    private String inquiryBalancePath = "/snap/v1.0/balance-inquiry";
    private String bankStatementPath = "/snap/v2.1/bank-statement";

    public String token() throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put(ISnapRequest.grantType, "client_credentials");

        String timestamp = curDate("yyyy-MM-dd'T'HH:mm:ssXXX", new Date());
        String stringToSign = clientId + "|" + timestamp;
        log.info("stringtosign : {}", stringToSign);

        String signature = RSAUtils.sign(stringToSign, privateKey,"SHA256withRSA");
        log.info("signature : {}", signature);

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
                .header(ISnapRequest.Header.X_EXTERNAL_ID, generateExternalId())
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
                .header(ISnapRequest.Header.X_EXTERNAL_ID, generateExternalId())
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
