
package com.buildasset.notificationservice.controller;

import com.buildasset.notificationservice.entity.Notification;
import com.buildasset.notificationservice.service.ContractorOwnershipService;
import com.buildasset.notificationservice.service.NotificationService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final ContractorOwnershipService ownershipService;

    @Value("${notification.internal-secret}")
    private String internalSecret;

    public NotificationController(
            NotificationService notificationService,
            ContractorOwnershipService ownershipService) {

        this.notificationService = notificationService;
        this.ownershipService = ownershipService;
    }

    // Internal service-to-service notification creation
    @PostMapping("/internal")
    public ResponseEntity<Notification> createInternalNotification(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestBody Notification notification) {

        boolean secretMatches = MessageDigest.isEqual(
                internalSecret.getBytes(StandardCharsets.UTF_8),
                secret.getBytes(StandardCharsets.UTF_8)
        );

        if (!secretMatches) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid internal secret"
            );
        }

        Notification created = notificationService.createNotification(
                notification.getContractorId(),
                notification.getRentalId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    // Get all notifications belonging to the logged-in contractor
    @GetMapping("/contractor/{contractorId}")
    public ResponseEntity<List<Notification>> getMyNotifications(
            @PathVariable Long contractorId,
            HttpServletRequest request) {

        Long loggedInContractorId =
                ownershipService.getCurrentContractorId(request);

        if (!loggedInContractorId.equals(contractorId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot view another contractor's notifications"
            );
        }

        return ResponseEntity.ok(
                notificationService.getMyNotifications(contractorId)
        );
    }

    // Get unread notifications belonging to the logged-in contractor
    @GetMapping("/contractor/{contractorId}/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(
            @PathVariable Long contractorId,
            HttpServletRequest request) {

        Long loggedInContractorId =
                ownershipService.getCurrentContractorId(request);

        if (!loggedInContractorId.equals(contractorId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot view another contractor's notifications"
            );
        }

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(contractorId)
        );
    }

    // Mark a notification as read, only if it belongs to the logged-in user
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Notification> markAsRead(
            @PathVariable Long notificationId,
            HttpServletRequest request) {

        Long loggedInContractorId =
                ownershipService.getCurrentContractorId(request);

        Notification updated = notificationService.markAsRead(
                notificationId,
                loggedInContractorId
        );

        return ResponseEntity.ok(updated);
    }
}
