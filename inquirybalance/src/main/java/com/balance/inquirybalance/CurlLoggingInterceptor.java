package com.balance.inquirybalance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Slf4j
public class CurlLoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(HttpRequest request,
                                        byte[] body,
                                        ClientHttpRequestExecution execution) throws IOException {

        long start = System.currentTimeMillis();

        StringBuilder curl = new StringBuilder();
        curl.append("\n================ HTTP REQUEST ================\n");
        curl.append("curl --location --request ")
                .append(request.getMethod())
                .append(" '")
                .append(request.getURI())
                .append("' \\\n");

        request.getHeaders().forEach((name, values) -> {
            values.forEach(value ->
                    curl.append("  --header '")
                            .append(name)
                            .append(": ")
                            .append(value)
                            .append("' \\\n"));
        });

        if (body.length > 0) {
            curl.append("  --data-raw '")
                    .append(new String(body, StandardCharsets.UTF_8))
                    .append("'\n");
        }

        curl.append("==============================================");

        log.info(curl.toString());

        ClientHttpResponse response = execution.execute(request, body);
        byte[] responseBody = StreamUtils.copyToByteArray(response.getBody());

        long duration = System.currentTimeMillis() - start;
        Charset charset = getResponseCharset(response.getHeaders());
        String responseBodyText = responseBody.length > 0 ? new String(responseBody, charset) : "";

        log.info(
                "\n================ HTTP RESPONSE ================\n" +
                        "Status   : {}\n" +
                        "Duration : {} ms\n" +
                        "Headers  : {}\n" +
                        "Body     : {}\n" +
                        "==============================================",
                response.getStatusCode(),
                duration,
                response.getHeaders(),
                responseBodyText);

        return response;
    }

    private Charset getResponseCharset(HttpHeaders headers) {
        MediaType contentType = headers.getContentType();
        return contentType != null && contentType.getCharset() != null
                ? contentType.getCharset()
                : StandardCharsets.UTF_8;
    }

}
