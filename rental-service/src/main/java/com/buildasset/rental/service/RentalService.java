
package com.buildasset.rental.service;

import com.buildasset.rental.dto.ContractorProfile;
import com.buildasset.rental.entity.Rental;
import com.buildasset.rental.entity.RentalStatus;
import com.buildasset.rental.repository.RentalRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@Service
public class RentalService {

    private final RentalRepository repository;
    private final RestClient restClient;

    public RentalService(
            RentalRepository repository,
            @Value("${contractor.service.base-url}") String contractorBaseUrl) {

        this.repository = repository;
        this.restClient = RestClient.create(contractorBaseUrl);
    }

    private Long getCurrentContractorId(String token) {

        ContractorProfile contractor = restClient.get()
                .uri("/api/contractors/me")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(ContractorProfile.class);

        if (contractor == null || contractor.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to identify authenticated contractor");
        }

        return contractor.getId();
    }

    private boolean isAdmin(String role) {
        return "ADMIN".equals(role);
    }

    private void checkOwnership(
            Rental rental, Long contractorId, String role) {

        if (!isAdmin(role) &&
                !Objects.equals(
                        rental.getContractorId(), contractorId)) {

            throw new AccessDeniedException(
                    "You cannot access another contractor's rental");
        }
    }

    public Rental createRental(
            Rental rental, String token, String role) {

        if (rental.getStartDate() == null ||
                rental.getEndDate() == null) {

            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (rental.getEndDate().isBefore(rental.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (rental.getDailyRate() == null ||
                rental.getDailyRate() <= 0) {

            throw new IllegalArgumentException(
                    "Daily rate must be greater than zero");
        }

        if (!isAdmin(role)) {
            rental.setContractorId(
                    getCurrentContractorId(token));
        } else if (rental.getContractorId() == null) {
            throw new IllegalArgumentException(
                    "Contractor ID is required for ADMIN");
        }

        rental.setStatus(RentalStatus.BOOKED);

        return repository.save(rental);
    }

    public List<Rental> getAllRentals() {
        return repository.findAll();
    }

    public Rental getRental(
            Long id, String token, String role) {

        Rental rental = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rental not found"));

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);
            checkOwnership(rental, contractorId, role);
        }

        return rental;
    }

    public List<Rental> getRentalsByContractor(
            Long requestedContractorId,
            String token,
            String role) {

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);

            if (!requestedContractorId.equals(contractorId)) {
                throw new AccessDeniedException(
                        "You cannot access another contractor's rentals");
            }
        }

        return repository.findByContractorId(
                requestedContractorId);
    }

    public List<Rental> getRentalsByEquipment(Long equipmentId) {
        return repository.findByEquipmentId(equipmentId);
    }

    public Rental updateRentalStatus(
            Long id, RentalStatus status) {

        Rental rental = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rental not found"));

        rental.setStatus(status);

        return repository.save(rental);
    }

    public void deleteRental(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Rental not found");
        }

        repository.deleteById(id);
    }
}
