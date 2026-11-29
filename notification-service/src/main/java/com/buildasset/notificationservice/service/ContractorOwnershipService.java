
package com.buildasset.notificationservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class ContractorOwnershipService {

    @Value("${contractor.service.base-url}")
    private String contractorServiceBaseUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public ContractorOwnershipService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Long getCurrentContractorId(HttpServletRequest request) {

        String authorizationHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, authorizationHeader);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = contractorServiceBaseUrl + "/api/contractors/me";

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                String.class
        );

        try {
            JsonNode json = objectMapper.readTree(response.getBody());

            if (json == null || !json.has("id")) {
                throw new RuntimeException(
                        "Contractor Service response does not contain id");
            }

            return json.get("id").asLong();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to parse Contractor Service response", e);
        }
    }
}
