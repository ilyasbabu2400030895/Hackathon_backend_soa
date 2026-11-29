
package com.buildasset.reviewfeedbackservice.service;

import com.buildasset.reviewfeedbackservice.dto.FeedbackRequest;
import com.buildasset.reviewfeedbackservice.entity.Feedback;
import com.buildasset.reviewfeedbackservice.repository.FeedbackRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional
    public Feedback createFeedback(
            FeedbackRequest request,
            Long contractorId) {

        if (feedbackRepository.existsByRentalIdAndContractorId(
                request.getRentalId(), contractorId)) {
            throw new RuntimeException(
                "Feedback already submitted for this rental");
        }

        Feedback feedback = new Feedback();

        feedback.setRentalId(request.getRentalId());
        feedback.setContractorId(contractorId);
        feedback.setEquipmentId(request.getEquipmentId());
        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment());

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedbackById(Long id) {
        return feedbackRepository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Feedback not found"));
    }

    public List<Feedback> getFeedbackByEquipment(Long equipmentId) {
        return feedbackRepository
            .findByEquipmentIdOrderByCreatedAtDesc(equipmentId);
    }

    public List<Feedback> getMyFeedback(Long contractorId) {
        return feedbackRepository
            .findByContractorIdOrderByCreatedAtDesc(contractorId);
    }

    @Transactional
    public Feedback updateFeedback(
            Long feedbackId,
            FeedbackRequest request,
            Long contractorId) {

        Feedback feedback = getFeedbackById(feedbackId);

        if (!feedback.getContractorId().equals(contractorId)) {
            throw new RuntimeException(
                "You are not allowed to update this feedback");
        }

        feedback.setRating(request.getRating());
        feedback.setComment(request.getComment());

        return feedbackRepository.save(feedback);
    }

    @Transactional
    public void deleteFeedback(Long feedbackId, Long contractorId) {

        Feedback feedback = getFeedbackById(feedbackId);

        if (!feedback.getContractorId().equals(contractorId)) {
            throw new RuntimeException(
                "You are not allowed to delete this feedback");
        }

        feedbackRepository.delete(feedback);
    }
}
