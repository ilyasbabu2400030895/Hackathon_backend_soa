
package com.buildasset.rental.service;

import com.buildasset.rental.dto.ContractorProfile;
import com.buildasset.rental.entity.Rental;
import com.buildasset.rental.entity.RentalStatus;
import com.buildasset.rental.repository.RentalRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class RentalService {

    private static final Logger logger =
            LoggerFactory.getLogger(RentalService.class);

    private final RentalRepository repository;

    private final RestClient contractorClient;
    private final RestClient notificationClient;
    private final RestClient dispatchClient;

    private final String internalSecret;

    public RentalService(
            RentalRepository repository,

            @Value("${contractor.service.base-url}")
            String contractorBaseUrl,

            @Value("${notification.service.base-url}")
            String notificationBaseUrl,

            @Value("${notification.internal-secret}")
            String internalSecret,

            @Value("${dispatch.service.base-url}")
            String dispatchBaseUrl) {

        this.repository = repository;

        this.contractorClient =
                RestClient.create(contractorBaseUrl);

        this.notificationClient =
                RestClient.create(notificationBaseUrl);

        this.dispatchClient =
                RestClient.create(dispatchBaseUrl);

        this.internalSecret = internalSecret;
    }

    // Get the currently logged-in contractor ID
    private Long getCurrentContractorId(String token) {

        ContractorProfile contractor = contractorClient.get()
                .uri("/api/contractors/me")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(ContractorProfile.class);

        if (contractor == null || contractor.getId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to identify authenticated contractor"
            );
        }

        return contractor.getId();
    }

    private boolean isAdmin(String role) {
        return "ADMIN".equals(role);
    }

    // Check rental ownership
    private void checkOwnership(
            Rental rental,
            Long contractorId,
            String role) {

        if (!isAdmin(role)
                && !Objects.equals(
                        rental.getContractorId(),
                        contractorId)) {

            throw new AccessDeniedException(
                    "You cannot access another contractor's rental"
            );
        }
    }

    // Send notification to Notification Service
    private void sendNotification(
            Long contractorId,
            String title,
            String message,
            String type,
            Long rentalId) {

        try {

            Map<String, Object> notification =
                    new HashMap<>();

            notification.put(
                    "contractorId",
                    contractorId
            );

            notification.put(
                    "title",
                    title
            );

            notification.put(
                    "message",
                    message
            );

            notification.put(
                    "type",
                    type
            );

            notification.put(
                    "relatedEntityId",
                    rentalId
            );

            notificationClient.post()
                    .uri("/api/notifications/internal")
                    .header(
                            "X-Internal-Secret",
                            internalSecret
                    )
                    .body(notification)
                    .retrieve()
                    .toBodilessEntity();

            logger.info(
                    "Notification sent for rental ID: {}",
                    rentalId
            );

        } catch (RestClientException e) {

            logger.error(
                    "Failed to send notification for rental ID: {}",
                    rentalId,
                    e
            );
        }
    }

    // =====================================================
    // AUTOMATIC DISPATCH CREATION
    // =====================================================

    private void createDispatchForRental(
            Rental rental,
            String token) {

        Map<String, Object> dispatchRequest =
                new HashMap<>();

        dispatchRequest.put(
                "rentalId",
                rental.getId()
        );

        dispatchRequest.put(
                "jobSite",
                "Pending job site assignment"
        );

        dispatchRequest.put(
                "dispatchDate",
                LocalDate.now().toString()
        );

        dispatchRequest.put(
                "returnDate",
                rental.getEndDate().toString()
        );

        try {

            dispatchClient.post()
                    .uri("/api/dispatches")
                    .header(
                            HttpHeaders.AUTHORIZATION,
                            token
                    )
                    .body(dispatchRequest)
                    .retrieve()
                    .toBodilessEntity();

            logger.info(
                    "Dispatch created successfully for rental ID: {}",
                    rental.getId()
            );

        } catch (RestClientException e) {

            logger.error(
                    "Failed to create dispatch for rental ID: {}",
                    rental.getId(),
                    e
            );

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Rental was saved, but dispatch creation failed. "
                            + "Please contact the administrator."
            );
        }
    }

    // =====================================================
    // CREATE RENTAL
    // =====================================================

    public Rental createRental(
            Rental rental,
            String token,
            String role) {

        if (rental.getStartDate() == null
                || rental.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (rental.getEndDate().isBefore(
                rental.getStartDate())) {

            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        if (rental.getDailyRate() == null
                || rental.getDailyRate() <= 0) {

            throw new IllegalArgumentException(
                    "Daily rate must be greater than zero"
            );
        }

        // Customer: set contractor ID from JWT
        if (!isAdmin(role)) {

            rental.setContractorId(
                    getCurrentContractorId(token)
            );

        } else if (rental.getContractorId() == null) {

            throw new IllegalArgumentException(
                    "Contractor ID is required for ADMIN"
            );
        }

        // Set initial rental status
        rental.setStatus(RentalStatus.BOOKED);

        // Save rental first
        Rental savedRental =
                repository.save(rental);

        logger.info(
                "Rental created successfully. Rental ID: {}",
                savedRental.getId()
        );

        // Automatically create a PENDING dispatch
        createDispatchForRental(
                savedRental,
                token
        );

        // Send rental booking notification
        sendNotification(
                savedRental.getContractorId(),

                "Rental Booked",

                "Your equipment rental has been booked successfully. "
                        + "Rental ID: "
                        + savedRental.getId(),

                "RENTAL_BOOKED",

                savedRental.getId()
        );

        return savedRental;
    }

    // =====================================================
    // GET ALL RENTALS
    // =====================================================

    public List<Rental> getAllRentals() {

        return repository.findAll();
    }

    // =====================================================
    // GET RENTAL BY ID
    // =====================================================

    public Rental getRental(
            Long id,
            String token,
            String role) {

        Rental rental = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rental not found"
                        )
                );

        if (!isAdmin(role)) {

            Long contractorId =
                    getCurrentContractorId(token);

            checkOwnership(
                    rental,
                    contractorId,
                    role
            );
        }

        return rental;
    }

    // =====================================================
    // GET RENTALS BY CONTRACTOR
    // =====================================================

    public List<Rental> getRentalsByContractor(
            Long requestedContractorId,
            String token,
            String role) {

        if (!isAdmin(role)) {

            Long contractorId =
                    getCurrentContractorId(token);

            if (!requestedContractorId.equals(
                    contractorId)) {

                throw new AccessDeniedException(
                        "You cannot access another contractor's rentals"
                );
            }
        }

        return repository.findByContractorId(
                requestedContractorId
        );
    }

    // =====================================================
    // GET RENTALS BY EQUIPMENT
    // =====================================================

    public List<Rental> getRentalsByEquipment(
            Long equipmentId) {

        return repository.findByEquipmentId(
                equipmentId
        );
    }

    // =====================================================
    // UPDATE RENTAL STATUS
    // =====================================================

    public Rental updateRentalStatus(
            Long id,
            RentalStatus status) {

        Rental rental = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rental not found"
                        )
                );

        RentalStatus previousStatus =
                rental.getStatus();

        rental.setStatus(status);

        // Save updated rental status
        Rental savedRental =
                repository.save(rental);

        // Notify customer only if status changed
        if (previousStatus != status) {

            String message =
                    "Your rental status has been updated to "
                            + status
                            + ". Rental ID: "
                            + savedRental.getId();

            sendNotification(
                    savedRental.getContractorId(),

                    "Rental Status Updated",

                    message,

                    "RENTAL_STATUS",

                    savedRental.getId()
            );
        }

        return savedRental;
    }

    // =====================================================
    // DELETE RENTAL
    // =====================================================

    public void deleteRental(Long id) {

        Rental rental = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rental not found"
                        )
                );

        repository.deleteById(id);

        // Notify customer after deletion
        sendNotification(
                rental.getContractorId(),

                "Rental Deleted",

                "Your rental with ID "
                        + id
                        + " has been deleted.",

                "RENTAL_DELETED",

                id
        );
    }
}
