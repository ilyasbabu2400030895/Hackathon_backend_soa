package com.buildasset.contractor.controller;

import com.buildasset.contractor.entity.Contractor;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.buildasset.contractor.service.ContractorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contractors")
public class ContractorController {

    private final ContractorService service;

    public ContractorController(ContractorService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Contractor> createContractor(
            @RequestBody Contractor contractor) {

        return ResponseEntity.ok(
                service.createContractor(contractor)
        );
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<Contractor>> getAllContractors() {

        return ResponseEntity.ok(
                service.getAllContractors()
        );
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Contractor> getContractor(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getContractor(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Contractor> updateContractor(
            @PathVariable Long id,
            @RequestBody Contractor contractor) {

        return ResponseEntity.ok(
                service.updateContractor(id, contractor)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteContractor(
            @PathVariable Long id) {

        service.deleteContractor(id);

        return ResponseEntity.ok(
                "Contractor deleted successfully"
        );
    }
    

@GetMapping("/me")
public ResponseEntity<Contractor> getCurrentContractor(
        Authentication authentication) {

    if (authentication == null ||
            !authentication.isAuthenticated()) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED
        );
    }

    return ResponseEntity.ok(
            service.getContractorByEmail(
                    authentication.getName()
            )
    );
}

}