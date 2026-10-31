
package com.buildasset.contractor.service;

import com.buildasset.contractor.entity.Contractor;
import com.buildasset.contractor.repository.ContractorRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ContractorService {

    private final ContractorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ContractorService(
            ContractorRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new contractor
    public Contractor createContractor(Contractor contractor) {

        if (contractor.getName() == null
                || contractor.getName().isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (contractor.getEmail() == null
                || contractor.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (contractor.getPassword() == null
                || contractor.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        // Prevent duplicate registration
        if (repository.existsByEmail(contractor.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        // Public registration always creates CUSTOMER
        contractor.setRole("CUSTOMER");

        contractor.setPassword(
                passwordEncoder.encode(contractor.getPassword())
        );

        return repository.save(contractor);
    }

    // Get all contractors
    public List<Contractor> getAllContractors() {
        return repository.findAll();
    }

    // Get contractor by ID
    public Contractor getContractor(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contractor not found"
                        ));
    }

    // Update contractor
    public Contractor updateContractor(
            Long id, Contractor updatedContractor) {

        Contractor existing = getContractor(id);

        existing.setName(updatedContractor.getName());
        existing.setEmail(updatedContractor.getEmail());
        existing.setPhone(updatedContractor.getPhone());
        existing.setCompanyName(updatedContractor.getCompanyName());

        return repository.save(existing);
    }

    // Delete contractor
    public void deleteContractor(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Contractor not found"
            );
        }

        repository.deleteById(id);
    }

    // Get contractor by email
    public Contractor getContractorByEmail(String email) {

        return repository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contractor not found"
                        ));
    }
}
