package com.zimmerh0.medicalclinic.repository;

import com.zimmerh0.medicalclinic.doctor.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Override
    @EntityGraph(attributePaths = "user")
    Page<Doctor> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"user", "facilities"})
    Optional<Doctor> findById(Long id);

    @Query("select distinct d from Doctor d left join fetch d.facilities where d.id in :ids")
    List<Doctor> findAllWithFacilitiesByIdIn(@Param("ids") List<Long> ids);

    boolean existsByUserId(Long userId);
}
