package com.dev.codearena.judging.piston;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PistonClient {
    private final RestClient restClient;

    public PistonClient(@Value("${piston.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                                    .baseUrl(baseUrl)
                                    .build();
    }

    public PistonExecuteResponse execute(PistonExecuteRequest request) {
        PistonExecuteResponse response = restClient.post()
                .uri("/api/v2/execute")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(PistonExecuteResponse.class);

        if (response == null || response.run() == null)
            throw new IllegalStateException("No response from server");
        return response;
    }
}
