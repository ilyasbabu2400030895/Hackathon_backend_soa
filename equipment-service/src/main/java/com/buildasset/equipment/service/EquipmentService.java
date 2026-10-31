
package com.buildasset.equipment.service;

import com.buildasset.equipment.entity.Equipment;
import com.buildasset.equipment.repository.EquipmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository repository;

    public EquipmentService(EquipmentRepository repository) {
        this.repository = repository;
    }

    public Equipment createEquipment(Equipment equipment) {

        if (equipment.getName() == null ||
                equipment.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment name is required");
        }

        if (equipment.getEquipmentCode() == null ||
                equipment.getEquipmentCode().isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment code is required");
        }

        if (repository.existsByEquipmentCode(
                equipment.getEquipmentCode())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Equipment code already exists");
        }

        return repository.save(equipment);
    }

    public List<Equipment> getAllEquipment() {
        return repository.findAll();
    }

    public Equipment getEquipment(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Equipment not found"));
    }

    public Equipment updateEquipment(
            Long id,
            Equipment updatedEquipment) {

        Equipment existing = getEquipment(id);

        existing.setName(updatedEquipment.getName());
        existing.setCategory(updatedEquipment.getCategory());
        existing.setModel(updatedEquipment.getModel());
        existing.setManufacturer(
                updatedEquipment.getManufacturer());
        existing.setLocation(updatedEquipment.getLocation());
        existing.setStatus(updatedEquipment.getStatus());
        existing.setDailyRate(updatedEquipment.getDailyRate());

        return repository.save(existing);
    }

    public void deleteEquipment(Long id) {

        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Equipment not found");
        }

        repository.deleteById(id);
    }
}
