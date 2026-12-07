package com.zimmerh0.medicalclinic.persistence;

import com.zimmerh0.medicalclinic.doctor.Doctor;
import com.zimmerh0.medicalclinic.facility.Facility;
import com.zimmerh0.medicalclinic.patient.Patient;
import com.zimmerh0.medicalclinic.service.PatientService;
import com.zimmerh0.medicalclinic.user.User;
import com.zimmerh0.medicalclinic.visit.Visit;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@Sql({"/sql/reset.sql", "/sql/clinic-api.sql"})
class RelationshipLifecycleIntegrationTest {

    @Autowired
    private EntityManager entityManager;
    @Autowired
    private PatientService patientService;

    @Test
    void deletePatient_NoRemoveCascade_KeepsUserAccount() {
        //when
        patientService.deletePatientByEmail("removable@mail.com");
        entityManager.flush();
        entityManager.clear();

        //then
        assertNull(entityManager.find(Patient.class, 302L));
        assertNotNull(entityManager.find(User.class, 107L));
    }

    @Test
    void deleteDoctor_NoRemoveCascade_KeepsUserAndSharedFacility() {
        //when
        entityManager.remove(entityManager.find(Doctor.class, 202L));
        entityManager.flush();
        entityManager.clear();

        //then
        assertNull(entityManager.find(Doctor.class, 202L));
        assertNotNull(entityManager.find(User.class, 105L));
        assertNotNull(entityManager.find(Facility.class, 401L));
        assertNotNull(entityManager.find(Doctor.class, 201L));
    }

    @Test
    void deleteVisit_NoRemoveCascade_KeepsDoctorFacilityAndPatient() {
        //when
        entityManager.remove(entityManager.find(Visit.class, 502L));
        entityManager.flush();
        entityManager.clear();

        //then
        assertNull(entityManager.find(Visit.class, 502L));
        assertNotNull(entityManager.find(Doctor.class, 201L));
        assertNotNull(entityManager.find(Facility.class, 401L));
        assertNotNull(entityManager.find(Patient.class, 301L));
    }
}
