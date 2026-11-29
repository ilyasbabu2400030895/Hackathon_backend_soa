
package com.buildasset.notificationservice.repository;

import com.buildasset.notificationservice.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByContractorIdOrderByCreatedAtDesc(
            Long contractorId
    );

    List<Notification> findByContractorIdAndReadFalseOrderByCreatedAtDesc(
            Long contractorId
    );
}
