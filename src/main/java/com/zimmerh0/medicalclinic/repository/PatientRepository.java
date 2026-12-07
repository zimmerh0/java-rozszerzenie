package com.zimmerh0.medicalclinic.repository;

import com.zimmerh0.medicalclinic.patient.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    @Override
    @EntityGraph(attributePaths = "user")
    Page<Patient> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Optional<Patient> findByUser_Email(String email);

    boolean existsByUser_Id(Long userId);
}
