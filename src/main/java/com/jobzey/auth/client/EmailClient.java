package com.jobzey.auth.client;
import com.jobzey.auth.dto.EmailRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EmailClient {
    private final RestClient restClient;
    public EmailClient(RestClient.Builder restClientBuilder,@Value("${jobzey.email-service.base-url}") String baseUrl) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public void sendEmail(EmailRequestDto emailRequestDto) {
        restClient.post()
                .uri("/api/v1/email/send")
                .body(emailRequestDto)
                .retrieve()
                .toBodilessEntity();
    }
}