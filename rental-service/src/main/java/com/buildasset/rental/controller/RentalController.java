
package com.buildasset.rental.controller;

import com.buildasset.rental.entity.Rental;
import com.buildasset.rental.entity.RentalStatus;
import com.buildasset.rental.service.RentalService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService service;

    public RentalController(RentalService service) {
        this.service = service;
    }

    private String getRole(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                ? "ADMIN" : "CUSTOMER";
    }

    @PostMapping
    public ResponseEntity<Rental> createRental(
            @RequestBody Rental rental,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.createRental(
                        rental, token, getRole(authentication))
        );
    }

    @GetMapping
    public ResponseEntity<List<Rental>> getAllRentals() {
        return ResponseEntity.ok(service.getAllRentals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rental> getRental(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getRental(
                        id, token, getRole(authentication))
        );
    }

    @GetMapping("/contractor/{contractorId}")
    public ResponseEntity<List<Rental>> getByContractor(
            @PathVariable Long contractorId,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getRentalsByContractor(
                        contractorId, token, getRole(authentication))
        );
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Rental>> getByEquipment(
            @PathVariable Long equipmentId) {

        return ResponseEntity.ok(
                service.getRentalsByEquipment(equipmentId)
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Rental> updateStatus(
            @PathVariable Long id,
            @RequestParam RentalStatus status) {

        return ResponseEntity.ok(
                service.updateRentalStatus(id, status)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRental(
            @PathVariable Long id) {

        service.deleteRental(id);

        return ResponseEntity.ok(
                "Rental deleted successfully");
    }
}
