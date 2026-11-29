
package com.buildasset.notificationservice.service;

import com.buildasset.notificationservice.entity.Notification;
import com.buildasset.notificationservice.repository.NotificationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(
            Long contractorId,
            Long rentalId,
            String title,
            String message,
            String type) {

        Notification notification = new Notification();

        notification.setContractorId(contractorId);
        notification.setRentalId(rentalId);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    public List<Notification> getMyNotifications(Long contractorId) {
        return notificationRepository
                .findByContractorIdOrderByCreatedAtDesc(contractorId);
    }

    public List<Notification> getUnreadNotifications(Long contractorId) {
        return notificationRepository
                .findByContractorIdAndReadFalseOrderByCreatedAtDesc(
                        contractorId
                );
    }

    public Notification markAsRead(
            Long notificationId,
            Long contractorId) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Notification not found"
                ));

        if (!notification.getContractorId().equals(contractorId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot modify another contractor's notification"
            );
        }

        notification.setRead(true);

        return notificationRepository.save(notification);
    }
}
