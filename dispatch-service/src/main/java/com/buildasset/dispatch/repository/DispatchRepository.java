package com.buildasset.dispatch.repository;

import com.buildasset.dispatch.entity.Dispatch;
import com.buildasset.dispatch.entity.DispatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DispatchRepository extends JpaRepository<Dispatch, Long> {

    List<Dispatch> findByRentalId(Long rentalId);

    List<Dispatch> findByEquipmentId(Long equipmentId);

    List<Dispatch> findByContractorId(Long contractorId);

    List<Dispatch> findByStatus(DispatchStatus status);
}