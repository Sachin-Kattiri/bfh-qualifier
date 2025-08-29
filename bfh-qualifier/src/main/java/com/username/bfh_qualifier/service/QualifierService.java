package com.username.bfh_qualifier.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Files;
import java.nio.file.Paths;

@Service
@RequiredArgsConstructor
@Slf4j
public class QualifierService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String GENERATE_URL =
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public void runFlow() {
        try {
            // Step 1: Generate webhook
            var requestBody = new RequestEntity<>(
                new Candidate("Kattiri Sachin", "22BCE20134", "sachin.22bce20134@vitapstudent.ac.in"),
                HttpMethod.POST,
                java.net.URI.create(GENERATE_URL)
            );

            ResponseEntity<WebhookResponse> response =
                restTemplate.exchange(requestBody, WebhookResponse.class);

            String webhook = response.getBody().getWebhook();
            String token = response.getBody().getAccessToken();

            log.info("Webhook: {}", webhook);
            log.info("Token: {}", token);

            // Step 2: Decide which SQL file
            String regNo = "22BCE20134"; // ideally read from props
            int lastTwo = Integer.parseInt(regNo.replaceAll("\\D+", "")
                                                .substring(regNo.length() - 2));
            String sqlFile = (lastTwo % 2 == 1) ? "src/main/resources/sql/q1.sql"
                                                : "src/main/resources/sql/q2.sql";

            String finalQuery = Files.readString(Paths.get(sqlFile)).trim();

            // Step 3: Submit answer
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token); // JWT
            headers.setContentType(MediaType.APPLICATION_JSON);

            String body = "{ \"finalQuery\": \"" + finalQuery.replace("\"", "\\\"") + "\" }";

            HttpEntity<String> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> result = restTemplate.postForEntity(webhook, entity, String.class);
            log.info("Submit response: {}", result.getBody());

        } catch (Exception e) {
            log.error("Error running flow", e);
        }
    }
}
