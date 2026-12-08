package com.zimmerh0.medicalclinic.service;

import com.zimmerh0.medicalclinic.dto.user.UpdateUserCommand;
import com.zimmerh0.medicalclinic.repository.DoctorRepository;
import com.zimmerh0.medicalclinic.repository.FacilityRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doAnswer;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:medicalclinic-transaction-tests;DB_CLOSE_ON_EXIT=FALSE")
@Sql({"/sql/reset.sql", "/sql/transactions.sql"})
@Sql(scripts = "/sql/reset.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
public class TransactionIntegrationTest {

    @MockitoSpyBean
    private UserService userService;
    @MockitoSpyBean
    private DoctorService doctorService;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private FacilityRepository facilityRepository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void updateUserById_ErrorAfterDatabaseUpdate_OriginalDataRestored() {
        //given
        Long userId = 101L;
        UpdateUserCommand command = new UpdateUserCommand("changed@mail.com", "changedPassword");

        doAnswer(invocation -> {
            invocation.callRealMethod();
            entityManager.flush();
            assertEquals("changed@mail.com", jdbcTemplate.queryForObject(
                    "select email from users where id = ?", String.class, userId));
            assertEquals("changedPassword", jdbcTemplate.queryForObject(
                    "select password from users where id = ?", String.class, userId));
            throw new IllegalStateException("Error after updating user");
        }).when(userService).updateUserById(userId, command);

        //when
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> userService.updateUserById(userId, command));

        //then
        assertEquals("Error after updating user", exception.getMessage());
        assertAll(
                () -> assertEquals("original@mail.com", jdbcTemplate.queryForObject(
                        "select email from users where id = ?", String.class, userId)),
                () -> assertEquals("originalPassword", jdbcTemplate.queryForObject(
                        "select password from users where id = ?", String.class, userId))
        );
    }

    @Test
    void assignFacility_ErrorAfterDatabaseInsert_NewRelationRolledBack() {
        //given
        Long doctorId = 201L;
        Long existingFacilityId = 401L;
        Long newFacilityId = 402L;

        doAnswer(invocation -> {
            invocation.callRealMethod();
            entityManager.flush();
            assertEquals(1, relationCount(doctorId, newFacilityId));
            throw new IllegalStateException("Error after assigning facility");
        }).when(doctorService).assignFacility(doctorId, newFacilityId);

        //when
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> doctorService.assignFacility(doctorId, newFacilityId));

        //then
        assertEquals("Error after assigning facility", exception.getMessage());
        assertAll(
                () -> assertEquals(0, relationCount(doctorId, newFacilityId)),
                () -> assertEquals(1, relationCount(doctorId, existingFacilityId)),
                () -> assertTrue(doctorRepository.existsById(doctorId)),
                () -> assertTrue(facilityRepository.existsById(newFacilityId))
        );
    }

    private int relationCount(Long doctorId, Long facilityId) {
        return jdbcTemplate.queryForObject(
                "select count(*) from doctor_facilities where doctor_id = ? and facility_id = ?",
                Integer.class, doctorId, facilityId);
    }
}
