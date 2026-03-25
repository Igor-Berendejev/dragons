package com.example.dragons.client.dragons;

import com.example.dragons.client.ApiResponseErrorHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;

@Configuration
public class MugloarDragonsClientConfig {
    @Value("${mugloar.dragons.api.endpoint}")
    private String apiEndpoint;

    @Bean("dragonsApiRestTemplate")
    public RestTemplate dragonsApiRestTemplate(RestTemplateBuilder builder) {
        return builder
                .uriTemplateHandler(new DefaultUriBuilderFactory(apiEndpoint))
                .errorHandler(new ApiResponseErrorHandler("Mugloar Dragons API"))
                .build();
    }

}
