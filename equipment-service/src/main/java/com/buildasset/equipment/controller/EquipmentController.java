package com.buildasset.equipment.controller;

import com.buildasset.equipment.entity.Equipment;
import com.buildasset.equipment.service.EquipmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService service;

    public EquipmentController(EquipmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Equipment> createEquipment(
            @RequestBody Equipment equipment) {

        return ResponseEntity.ok(
                service.createEquipment(equipment)
        );
    }

    @GetMapping
    public ResponseEntity<List<Equipment>> getAllEquipment() {

        return ResponseEntity.ok(
                service.getAllEquipment()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipment> getEquipment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                service.getEquipment(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipment> updateEquipment(
            @PathVariable Long id,
            @RequestBody Equipment equipment) {

        return ResponseEntity.ok(
                service.updateEquipment(id, equipment)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEquipment(
            @PathVariable Long id) {

        service.deleteEquipment(id);

        return ResponseEntity.ok(
                "Equipment deleted successfully"
        );
    }
}