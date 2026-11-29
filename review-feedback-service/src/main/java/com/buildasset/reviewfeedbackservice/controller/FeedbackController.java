
package com.buildasset.reviewfeedbackservice.controller;

import com.buildasset.reviewfeedbackservice.dto.FeedbackRequest;
import com.buildasset.reviewfeedbackservice.entity.Feedback;
import com.buildasset.reviewfeedbackservice.service.FeedbackService;
import com.buildasset.reviewfeedbackservice.service.ContractorOwnershipService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final ContractorOwnershipService ownershipService;

    public FeedbackController(
            FeedbackService feedbackService,
            ContractorOwnershipService ownershipService) {

        this.feedbackService = feedbackService;
        this.ownershipService = ownershipService;
    }

    // CUSTOMER: Submit feedback
    @PostMapping
    public ResponseEntity<Feedback> createFeedback(
            @Valid @RequestBody FeedbackRequest request,
            HttpServletRequest httpRequest) {

        Long contractorId =
                ownershipService.getCurrentContractorId(
                        httpRequest);

        Feedback feedback =
                feedbackService.createFeedback(
                        request, contractorId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(feedback);
    }

    // ADMIN: Get all feedback
    @GetMapping
    public ResponseEntity<?> getAllFeedback(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ADMIN"));

        if (!isAdmin) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Only admins can view all feedback");
        }

        return ResponseEntity.ok(
                feedbackService.getAllFeedback());
    }

    // CUSTOMER: Get my feedback
    @GetMapping("/me")
    public ResponseEntity<List<Feedback>> getMyFeedback(
            HttpServletRequest request) {

        Long contractorId =
                ownershipService.getCurrentContractorId(
                        request);

        return ResponseEntity.ok(
                feedbackService.getMyFeedback(contractorId));
    }

    // Get feedback by equipment
    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Feedback>>
            getFeedbackByEquipment(
                    @PathVariable Long equipmentId) {

        return ResponseEntity.ok(
                feedbackService.getFeedbackByEquipment(
                        equipmentId));
    }

    // Get feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feedbackService.getFeedbackById(id));
    }

    // CUSTOMER: Update own feedback
    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(
            @PathVariable Long id,
            @Valid @RequestBody FeedbackRequest request,
            HttpServletRequest httpRequest) {

        Long contractorId =
                ownershipService.getCurrentContractorId(
                        httpRequest);

        return ResponseEntity.ok(
                feedbackService.updateFeedback(
                        id, request, contractorId));
    }

    // CUSTOMER: Delete own feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(
            @PathVariable Long id,
            HttpServletRequest request) {

        Long contractorId =
                ownershipService.getCurrentContractorId(
                        request);

        feedbackService.deleteFeedback(
                id, contractorId);

        return ResponseEntity.ok(
                "Feedback deleted successfully");
    }
}
