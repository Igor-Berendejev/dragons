package com.example.dragons.client;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;

import static org.springframework.util.StringUtils.hasLength;

public class ApiException extends RuntimeException {

    public ApiException(String apiId, String path, HttpMethod method, HttpStatusCode statusCode, String cause) {
        super(buildMessage(apiId, path, method, statusCode, cause));
    }

    private static String buildMessage(String apiId, String path, HttpMethod method, HttpStatusCode statusCode, String cause) {
        var messageBuilder = new StringBuilder(apiId);
        messageBuilder
                .append(" call failed at [")
                .append(method.name())
                .append("]")
                .append(path)
                .append(" with status code ")
                .append(statusCode.value());
        if (hasLength(cause)) {
            messageBuilder.append(cause);
        }
        return messageBuilder.toString();
    }
}
