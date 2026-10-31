package com.buildasset.equipment.repository;

import com.buildasset.equipment.entity.Equipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EquipmentRepository extends JpaRepository<Equipment, Long> {

    boolean existsByEquipmentCode(String equipmentCode);

    Optional<Equipment> findByEquipmentCode(String equipmentCode);
}