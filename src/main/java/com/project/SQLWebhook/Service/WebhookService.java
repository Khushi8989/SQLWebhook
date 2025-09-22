package com.project.SQLWebhook.Service;

import com.project.SQLWebhook.model.FinalQueryRequest;
import com.project.SQLWebhook.model.WebhookRequest;
import com.project.SQLWebhook.model.WebhookResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    @Autowired
    private RestTemplate restTemplate;

    @PostConstruct
    public void init() {
        try {
            // Step 1: Generate Webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                    generateUrl, HttpMethod.POST, entity, WebhookResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                WebhookResponse webhookResponse = response.getBody();

                // Step 2: Solve SQL Problem
                String finalSqlQuery = solveSqlProblem(request.getRegNo());

                // Step 3: Submit the final query
                submitFinalQuery(webhookResponse, finalSqlQuery);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String solveSqlProblem(String regNo) {
        // Example logic: choose based on last digit
        char lastDigit = regNo.charAt(regNo.length() - 1);
        if ((lastDigit - '0') % 2 == 0) {
            // Even → Question 2 SQL
            return "SELECT * FROM orders WHERE amount > 1000;";
        } else {
            // Odd → Question 1 SQL
            return "SELECT name, email FROM users WHERE active = 1;";
        }
    }

    private void submitFinalQuery(WebhookResponse webhookResponse, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(webhookResponse.getAccessToken());

        FinalQueryRequest queryRequest = new FinalQueryRequest(finalQuery);
        HttpEntity<FinalQueryRequest> entity = new HttpEntity<>(queryRequest, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                webhookResponse.getWebhook(), HttpMethod.POST, entity, String.class);

        System.out.println("Submission Response: " + response.getBody());
    }
}
