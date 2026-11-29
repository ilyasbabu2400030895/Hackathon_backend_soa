
package com.buildasset.reviewfeedbackservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ContractorOwnershipService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${contractor.service.base-url}")
    private String contractorServiceUrl;

    public ContractorOwnershipService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public Long getCurrentContractorId(
            HttpServletRequest request) {

        String authorization =
                request.getHeader("Authorization");

        if (authorization == null ||
                !authorization.startsWith("Bearer ")) {
            throw new RuntimeException(
                    "Authorization token is missing");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authorization);

        HttpEntity<Void> entity =
                new HttpEntity<>(headers);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        contractorServiceUrl
                                + "/api/contractors/me",
                        HttpMethod.GET,
                        entity,
                        String.class);

        try {
            JsonNode json =
                    objectMapper.readTree(response.getBody());

            JsonNode idNode = json.get("id");

            if (idNode == null || idNode.isNull()) {
                throw new RuntimeException(
                        "Contractor ID not found");
            }

            return idNode.asLong();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to get contractor ID", e);
        }
    }
}
