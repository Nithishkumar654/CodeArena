package com.dev.codearenaworker.judging.piston;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class PistonClient {
    private final RestClient restClient;

    public PistonClient(@Value("${piston.base-url}") String baseUrl) {
        var httpClient = HttpClient.newBuilder()
                                   .version(HttpClient.Version.HTTP_1_1)
                                   .build();
        var requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(15));

        this.restClient = RestClient.builder()
                                    .baseUrl(baseUrl)
                                    .requestFactory(requestFactory)
                                    .build();
    }

    public PistonExecuteResponse execute(PistonExecuteRequest request) {
        PistonExecuteResponse response = restClient.post()
                                                   .uri("/api/v2/execute")
                                                   .contentType(MediaType.APPLICATION_JSON)
                                                   .body(request)
                                                   .retrieve()
                                                   .body(PistonExecuteResponse.class);

        if (response == null || (response.run() == null && response.compile() == null))
            throw new IllegalStateException("No response from server");
        return response;
    }
}
