
package com.buildasset.dispatch.service;

import com.buildasset.dispatch.dto.ContractorProfile;
import com.buildasset.dispatch.dto.RentalProfile;
import com.buildasset.dispatch.entity.Dispatch;
import com.buildasset.dispatch.entity.DispatchStatus;
import com.buildasset.dispatch.repository.DispatchRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class DispatchService {

    private final DispatchRepository repository;
    private final RestClient contractorClient;
    private final RestClient rentalClient;

    public DispatchService(
            DispatchRepository repository,
            @Value("${contractor.service.base-url}") String contractorUrl,
            @Value("${rental.service.base-url}") String rentalUrl) {

        this.repository = repository;
        this.contractorClient = RestClient.create(contractorUrl);
        this.rentalClient = RestClient.create(rentalUrl);
    }

    private boolean isAdmin(String role) {
        return "ADMIN".equals(role);
    }

    private Long getCurrentContractorId(String token) {

        ContractorProfile contractor = contractorClient.get()
                .uri("/api/contractors/me")
                .header(HttpHeaders.AUTHORIZATION, token)
                .retrieve()
                .body(ContractorProfile.class);

        if (contractor == null || contractor.getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to identify contractor");
        }

        return contractor.getId();
    }

    private RentalProfile getVerifiedRental(
            Long rentalId, String token) {

        try {
            RentalProfile rental = rentalClient.get()
                    .uri("/api/rentals/{id}", rentalId)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve()
                    .body(RentalProfile.class);

            if (rental == null ||
                    rental.getId() == null ||
                    rental.getContractorId() == null ||
                    rental.getEquipmentId() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Invalid rental details");
            }

            return rental;

        } catch (RestClientResponseException ex) {

            if (ex.getStatusCode().value() == 403) {
                throw new AccessDeniedException(
                        "You cannot access another contractor's rental");
            }

            if (ex.getStatusCode().value() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rental not found");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to verify rental");
        }
    }
    private void checkOwnership(
            Dispatch dispatch,
            Long contractorId,
            String role) {

        if (!isAdmin(role) &&
                !Objects.equals(
                        contractorId, dispatch.getContractorId())) {

            throw new AccessDeniedException(
                    "You cannot access another contractor's dispatch");
        }
    }

    public Dispatch createDispatch(
            Dispatch dispatch,
            String token,
            String role) {

        if (dispatch.getDispatchDate() == null) {
            throw new IllegalArgumentException(
                    "Dispatch date is required");
        }

        if (dispatch.getJobSite() == null ||
                dispatch.getJobSite().isBlank()) {

            throw new IllegalArgumentException(
                    "Job site is required");
        }

        if (dispatch.getRentalId() == null) {
            throw new IllegalArgumentException(
                    "Rental ID is required");
        }

        RentalProfile rental = getVerifiedRental(
                dispatch.getRentalId(), token);

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);

            if (!contractorId.equals(rental.getContractorId())) {
                throw new AccessDeniedException(
                        "You cannot dispatch another contractor's rental");
            }
        }

        dispatch.setContractorId(rental.getContractorId());
        dispatch.setEquipmentId(rental.getEquipmentId());
        dispatch.setStatus(DispatchStatus.PENDING);

        return repository.save(dispatch);
    }

    public List<Dispatch> getAllDispatches() {
        return repository.findAll();
    }

    public Dispatch getDispatch(
            Long id, String token, String role) {

        Dispatch dispatch = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Dispatch not found"));

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);
            checkOwnership(dispatch, contractorId, role);
        }

        return dispatch;
    }

    public List<Dispatch> getByRental(
            Long rentalId, String token, String role) {

        RentalProfile rental = getVerifiedRental(rentalId, token);

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);

            if (!contractorId.equals(rental.getContractorId())) {
                throw new AccessDeniedException(
                        "You cannot access another contractor's rental dispatches");
            }
        }

        return repository.findByRentalId(rentalId);
    }

    public List<Dispatch> getByEquipment(Long equipmentId) {
        return repository.findByEquipmentId(equipmentId);
    }

    public List<Dispatch> getByContractor(
            Long requestedContractorId,
            String token,
            String role) {

        if (!isAdmin(role)) {
            Long contractorId = getCurrentContractorId(token);

            if (!contractorId.equals(requestedContractorId)) {
                throw new AccessDeniedException(
                        "You cannot access another contractor's dispatches");
            }
        }

        return repository.findByContractorId(
                requestedContractorId);
    }

    public Dispatch updateStatus(
            Long id,
            DispatchStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Dispatch status is required");
        }

        Dispatch dispatch = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Dispatch not found"));

        dispatch.setStatus(status);

        if (status == DispatchStatus.DELIVERED &&
                dispatch.getDeliveryDate() == null) {

            dispatch.setDeliveryDate(LocalDate.now());
        }

        if (status == DispatchStatus.RETURNED &&
                dispatch.getReturnDate() == null) {

            dispatch.setReturnDate(LocalDate.now());
        }

        return repository.save(dispatch);
    }

    public void deleteDispatch(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Dispatch not found");
        }

        repository.deleteById(id);
    }
}
