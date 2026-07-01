package com.yugo.analytics.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class FeignErrorDecoderConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomFeignErrorDecoder();
    }

    public static class CustomFeignErrorDecoder implements ErrorDecoder {
        private final ObjectMapper objectMapper = new ObjectMapper();

        @Override
        public Exception decode(String methodKey, Response response) {
            String message = "Unknown error";
            try {
                String body = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
                JsonNode json = objectMapper.readTree(body);
                if (json.has("message")) message = json.get("message").asText();
            } catch (IOException ignored) {}
            return new ResponseStatusException(HttpStatus.valueOf(response.status()), message);
        }
    }
}
