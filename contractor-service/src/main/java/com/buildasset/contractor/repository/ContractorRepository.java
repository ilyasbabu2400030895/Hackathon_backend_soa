package com.buildasset.contractor.repository;

import com.buildasset.contractor.entity.Contractor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContractorRepository extends JpaRepository<Contractor, Long> {

    boolean existsByEmail(String email);

    Optional<Contractor> findByEmail(String email);
}