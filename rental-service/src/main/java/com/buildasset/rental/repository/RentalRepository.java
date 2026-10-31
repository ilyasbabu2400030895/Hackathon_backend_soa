package com.buildasset.rental.repository;

import com.buildasset.rental.entity.Rental;
import com.buildasset.rental.entity.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByContractorId(Long contractorId);

    List<Rental> findByEquipmentId(Long equipmentId);

    List<Rental> findByStatus(RentalStatus status);
}