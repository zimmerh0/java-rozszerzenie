package com.zimmerh0.medicalclinic.persistence;

import com.zimmerh0.medicalclinic.doctor.Doctor;
import com.zimmerh0.medicalclinic.dto.doctor.DoctorMapper;
import com.zimmerh0.medicalclinic.dto.doctor.DoctorDto;
import com.zimmerh0.medicalclinic.dto.patient.PatientMapper;
import com.zimmerh0.medicalclinic.dto.patient.PatientDto;
import com.zimmerh0.medicalclinic.dto.visit.VisitMapper;
import com.zimmerh0.medicalclinic.dto.visit.VisitDto;
import com.zimmerh0.medicalclinic.patient.Patient;
import com.zimmerh0.medicalclinic.repository.DoctorRepository;
import com.zimmerh0.medicalclinic.repository.PatientRepository;
import com.zimmerh0.medicalclinic.service.DoctorService;
import com.zimmerh0.medicalclinic.visit.Visit;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@Sql({"/sql/reset.sql", "/sql/pagination-21.sql", "/sql/doctor-facilities-21.sql"})
class FetchPlanIntegrationTest {

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private DoctorService doctorService;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private VisitMapper visitMapper;

    @BeforeEach
    void clearPersistenceContext() {
        entityManager.clear();
    }

    @Test
    void patientPage_EntityGraph_LoadsUsersBeforeMapping() {
        //when
        Page<Patient> page = patientRepository.findAll(PageRequest.of(0, 20, Sort.by("id")));
        assertTrue(page.getContent().stream().allMatch(patient -> Hibernate.isInitialized(patient.getUser())));
        Page<PatientDto> result = page.map(patientMapper::toDto);

        //then
        assertEquals(21, result.getTotalElements());
        assertEquals(20, result.getContent().size());
        assertEquals("user1@mail.com", result.getContent().getFirst().email());
        entityManager.clear();
        assertDoesNotThrow(() -> page.map(patientMapper::toDto));
    }

    @Test
    void patientByEmail_EntityGraph_LoadsUserBeforeMapping() {
        //when
        Patient patient = patientRepository.findByUser_Email("user1@mail.com").orElseThrow();
        entityManager.clear();
        PatientDto result = patientMapper.toDto(patient);

        //then
        assertEquals("user1@mail.com", result.email());
    }

    @Test
    void doctorPage_TwoPhaseFetching_PreservesPageAndLoadsFacilities() {
        //when
        Page<Doctor> page = doctorService.getAllDoctors(PageRequest.of(0, 20, Sort.by("id")));
        assertTrue(page.getContent().stream().allMatch(doctor -> Hibernate.isInitialized(doctor.getUser())));
        assertTrue(page.getContent().stream().allMatch(doctor -> Hibernate.isInitialized(doctor.getFacilities())));
        Page<DoctorDto> result = page.map(doctorMapper::toDto);

        //then
        assertEquals(21, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
        assertEquals(20, result.getContent().size());
        assertEquals(1L, result.getContent().getFirst().id());
        assertEquals(20L, result.getContent().getLast().id());
        assertTrue(result.getContent().stream().allMatch(doctor -> doctor.facilities().size() == 1));
        entityManager.clear();
        assertDoesNotThrow(() -> page.map(doctorMapper::toDto));
    }

    @Test
    void doctorPage_LastPage_DoesNotLoadOtherDoctors() {
        //when
        Page<Doctor> page = doctorService.getAllDoctors(PageRequest.of(1, 20, Sort.by("id")));
        entityManager.clear();
        assertTrue(page.getContent().stream().allMatch(doctor -> Hibernate.isInitialized(doctor.getUser())));
        assertTrue(page.getContent().stream().allMatch(doctor -> Hibernate.isInitialized(doctor.getFacilities())));
        Page<DoctorDto> result = page.map(doctorMapper::toDto);

        //then
        assertEquals(21, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(21L, result.getContent().getFirst().id());
        assertEquals("Facility 21", result.getContent().getFirst().facilities().iterator().next().name());
    }

    @Test
    void doctorById_EntityGraph_LoadsUserAndFacilitiesBeforeMapping() {
        //when
        Doctor doctor = doctorRepository.findById(1L).orElseThrow();
        DoctorDto result = doctorMapper.toDto(doctor);
        entityManager.clear();

        //then
        assertEquals("user1@mail.com", result.email());
        assertEquals(1, result.facilities().size());
        assertDoesNotThrow(() -> doctorMapper.toDto(doctor));
    }

    @Test
    void directPatientLookup_LazyMapping_DoesNotLoadUserUntilNeeded() {
        //when
        Patient patient = entityManager.find(Patient.class, 1L);

        //then
        assertFalse(Hibernate.isInitialized(patient.getUser()));
        assertEquals("user1@mail.com", patient.getUser().getEmail());
        assertTrue(Hibernate.isInitialized(patient.getUser()));
    }

    @Test
    @Sql({"/sql/reset.sql", "/sql/clinic-api.sql"})
    void visitDto_OnlyRelationshipIds_DoesNotLoadRelatedEntities() {
        //when
        Visit visit = entityManager.find(Visit.class, 502L);
        entityManager.clear();
        VisitDto result = visitMapper.toDto(visit);

        //then
        assertEquals(201L, result.doctorId());
        assertEquals(401L, result.facilityId());
        assertEquals(301L, result.patientId());
        assertFalse(Hibernate.isInitialized(visit.getDoctor()));
        assertFalse(Hibernate.isInitialized(visit.getFacility()));
        assertFalse(Hibernate.isInitialized(visit.getPatient()));
    }
}
