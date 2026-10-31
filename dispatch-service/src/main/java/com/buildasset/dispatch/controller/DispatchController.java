
package com.buildasset.dispatch.controller;

import com.buildasset.dispatch.entity.Dispatch;
import com.buildasset.dispatch.entity.DispatchStatus;
import com.buildasset.dispatch.service.DispatchService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatches")
public class DispatchController {

    private final DispatchService service;

    public DispatchController(DispatchService service) {
        this.service = service;
    }

    private String getRole(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                ? "ADMIN" : "CUSTOMER";
    }

    @PostMapping
    public ResponseEntity<Dispatch> createDispatch(
            @RequestBody Dispatch dispatch,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.createDispatch(dispatch, token, getRole(authentication))
        );
    }

    @GetMapping
    public ResponseEntity<List<Dispatch>> getAllDispatches() {
        return ResponseEntity.ok(service.getAllDispatches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Dispatch> getDispatch(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getDispatch(id, token, getRole(authentication))
        );
    }

    @GetMapping("/rental/{rentalId}")
    public ResponseEntity<List<Dispatch>> getByRental(
            @PathVariable Long rentalId,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getByRental(rentalId, token, getRole(authentication))
        );
    }

    @GetMapping("/equipment/{equipmentId}")
    public ResponseEntity<List<Dispatch>> getByEquipment(
            @PathVariable Long equipmentId) {

        return ResponseEntity.ok(service.getByEquipment(equipmentId));
    }

    @GetMapping("/contractor/{contractorId}")
    public ResponseEntity<List<Dispatch>> getByContractor(
            @PathVariable Long contractorId,
            @RequestHeader("Authorization") String token,
            Authentication authentication) {

        return ResponseEntity.ok(
                service.getByContractor(
                        contractorId, token, getRole(authentication))
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Dispatch> updateStatus(
            @PathVariable Long id,
            @RequestParam DispatchStatus status) {

        return ResponseEntity.ok(service.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDispatch(@PathVariable Long id) {

        service.deleteDispatch(id);

        return ResponseEntity.ok("Dispatch deleted successfully");
    }
}
