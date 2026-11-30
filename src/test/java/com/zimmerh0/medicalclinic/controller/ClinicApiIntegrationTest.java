package com.zimmerh0.medicalclinic.controller;

import com.zimmerh0.medicalclinic.dto.doctor.CreateDoctorDto;
import com.zimmerh0.medicalclinic.dto.facility.CreateFacilityDto;
import com.zimmerh0.medicalclinic.dto.patient.ChangePasswordCommand;
import com.zimmerh0.medicalclinic.dto.patient.CreatePatientDto;
import com.zimmerh0.medicalclinic.dto.user.CreateUserCommand;
import com.zimmerh0.medicalclinic.dto.user.UpdateUserCommand;
import com.zimmerh0.medicalclinic.dto.visit.BookVisitDto;
import com.zimmerh0.medicalclinic.dto.visit.CreateVisitCommand;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql({"/sql/reset.sql", "/sql/clinic-api.sql"})
class ClinicApiIntegrationTest {

    private static final long USER_ID = 101L;
    private static final long DOCTOR_ID = 201L;
    private static final long SECOND_DOCTOR_ID = 202L;
    private static final long PATIENT_ID = 301L;
    private static final long FACILITY_ID = 401L;
    private static final long SECOND_FACILITY_ID = 402L;
    private static final long AVAILABLE_VISIT_ID = 501L;
    private static final long BOOKED_VISIT_ID = 502L;
    private static final long PAST_VISIT_ID = 503L;
    private static final long MISSING_ID = 999L;
    private static final LocalDateTime START = LocalDateTime.of(2099, 1, 1, 10, 0);

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private EntityManager entityManager;

    @Test
    void getUser_ExistingUser_ReturnsUserWithoutPassword() throws Exception {
        mockMvc.perform(get("/api/users/{id}", USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("anna@mail.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void getUser_MissingUser_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/users/{id}", MISSING_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void createUser_ValidRequest_SavesUser() throws Exception {
        CreateUserCommand command = new CreateUserCommand("new@mail.com", "123");
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value(command.email()))
                .andExpect(jsonPath("$.password").doesNotExist());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from users where email = ?", Integer.class, command.email()));
    }

    @Test
    void createUser_DuplicateEmail_ReturnsConflict() throws Exception {
        CreateUserCommand command = new CreateUserCommand("other@mail.com", "123");
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isConflict());
    }

    @Test
    void updateUser_UnchangedEmail_UpdatesPassword() throws Exception {
        UpdateUserCommand command = new UpdateUserCommand("anna@mail.com", "changed");
        mockMvc.perform(put("/api/users/{id}", USER_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk());
        entityManager.flush();
        assertEquals(command.password(), jdbcTemplate.queryForObject(
                "select password from users where id = ?", String.class, USER_ID));
    }

    @Test
    void updateUser_AvailableEmail_UpdatesEmail() throws Exception {
        UpdateUserCommand command = new UpdateUserCommand("new@mail.com", "changed");
        mockMvc.perform(put("/api/users/{id}", USER_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(command.email()));
        entityManager.flush();
        assertEquals(command.email(), jdbcTemplate.queryForObject(
                "select email from users where id = ?", String.class, USER_ID));
    }

    @Test
    void updateUser_DuplicateEmail_ReturnsConflictAndKeepsOriginalData() throws Exception {
        UpdateUserCommand command = new UpdateUserCommand("other@mail.com", "changed");
        mockMvc.perform(put("/api/users/{id}", USER_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isConflict());
        assertEquals("anna@mail.com", jdbcTemplate.queryForObject(
                "select email from users where id = ?", String.class, USER_ID));
    }

    @Test
    void deleteUser_NoProfile_RemovesUser() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", USER_ID))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from users where id = ?", Integer.class, USER_ID));
    }

    @ParameterizedTest
    @ValueSource(longs = {103L, 104L})
    void deleteUser_DoctorOrPatientProfile_ReturnsConflict(long userId) throws Exception {
        mockMvc.perform(delete("/api/users/{id}", userId))
                .andExpect(status().isConflict());
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from users where id = ?", Integer.class, userId));
    }

    @Test
    void createDoctor_ExistingUser_SavesDoctor() throws Exception {
        CreateDoctorDto dto = new CreateDoctorDto(106L, "John", "Smith", "Dentist");
        mockMvc.perform(post("/api/doctors").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("unassigned@mail.com"));
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from doctors where user_id = ?", Integer.class, dto.userId()));
    }

    @Test
    void createPatient_ExistingUser_SavesPatient() throws Exception {
        CreatePatientDto dto = new CreatePatientDto(106L, "NEW123", "Anne", "Smith",
                "123456789", LocalDate.of(2000, 1, 2));
        mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("unassigned@mail.com"));
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from patients where user_id = ?", Integer.class, dto.userId()));
    }

    @Test
    void createFacility_ValidRequest_SavesFacility() throws Exception {
        CreateFacilityDto dto = new CreateFacilityDto("New clinic", "Warsaw", "00-001", "Test Street", "3");
        mockMvc.perform(post("/api/facilities").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(dto.name()));
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from facilities where name = ?", Integer.class, dto.name()));
    }

    @Test
    void assignFacility_ExistingDoctorAndFacility_SavesRelation() throws Exception {
        mockMvc.perform(put("/api/doctors/{doctorId}/facilities/{facilityId}", DOCTOR_ID, SECOND_FACILITY_ID))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from doctor_facilities where doctor_id = ? and facility_id = ?",
                Integer.class, DOCTOR_ID, SECOND_FACILITY_ID));
    }

    @Test
    void getDoctor_AssignedFacility_ReturnsFacility() throws Exception {
        mockMvc.perform(get("/api/doctors/{id}", DOCTOR_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facilities[0].id").value(FACILITY_ID));
    }

    @Test
    void getFacility_ExistingFacility_ReturnsFacility() throws Exception {
        mockMvc.perform(get("/api/facilities/{id}", FACILITY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Clinic"));
    }

    @Test
    void createVisit_AvailableTime_CreatesUnbookedVisit() throws Exception {
        CreateVisitCommand command = new CreateVisitCommand(DOCTOR_ID, FACILITY_ID, START.plusHours(2), START.plusHours(3));
        String response = mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.doctorId").value(DOCTOR_ID))
                .andReturn().getResponse().getContentAsString();
        long visitId = objectMapper.readTree(response).path("id").asLong();
        entityManager.flush();
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from visits where id = ? and patient_id is null", Integer.class, visitId));
    }

    @Test
    void createVisit_OverlappingTimeInAnotherFacility_ReturnsConflict() throws Exception {
        CreateVisitCommand command = new CreateVisitCommand(DOCTOR_ID, SECOND_FACILITY_ID, START.plusMinutes(15), START.plusHours(1));
        mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isConflict());
        assertEquals(3, jdbcTemplate.queryForObject("select count(*) from visits", Integer.class));
    }

    @Test
    void createVisit_StartAtPreviousVisitEnd_CreatesVisit() throws Exception {
        CreateVisitCommand command = new CreateVisitCommand(DOCTOR_ID, FACILITY_ID, START.plusMinutes(45), START.plusHours(1));
        mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated());
    }

    @Test
    void createVisit_DifferentDoctorAtSameTime_CreatesVisit() throws Exception {
        CreateVisitCommand command = new CreateVisitCommand(SECOND_DOCTOR_ID, FACILITY_ID, START, START.plusMinutes(45));
        mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.doctorId").value(SECOND_DOCTOR_ID));
        entityManager.flush();
        assertEquals(2, jdbcTemplate.queryForObject(
                "select count(*) from visits where start_date = ?", Integer.class, START));
    }

    @ParameterizedTest
    @CsvSource({
            "2000-01-01T10:00:00, 2000-01-01T10:45:00",
            "2099-01-01T10:00:00, 2099-01-01T10:00:00",
            "2099-01-01T10:00:00, 2099-01-01T09:45:00",
            "2099-01-01T10:01:00, 2099-01-01T10:45:00",
            "2099-01-01T10:00:00, 2099-01-01T10:46:00",
            "2099-01-01T10:00:01, 2099-01-01T10:45:00",
            "2099-01-01T10:00:00, 2099-01-01T10:45:00.000000001"
    })
    void createVisit_InvalidDates_ReturnsBadRequest(String startDate, String endDate) throws Exception {
        CreateVisitCommand command = new CreateVisitCommand(DOCTOR_ID, FACILITY_ID,
                LocalDateTime.parse(startDate), LocalDateTime.parse(endDate));
        mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
        assertEquals(3, jdbcTemplate.queryForObject("select count(*) from visits", Integer.class));
    }

    @Test
    void bookVisit_AvailableVisit_AssignsPatient() throws Exception {
        BookVisitDto dto = new BookVisitDto(PATIENT_ID);
        mockMvc.perform(put("/api/visits/{visitId}/book", AVAILABLE_VISIT_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(PATIENT_ID, jdbcTemplate.queryForObject(
                "select patient_id from visits where id = ?", Long.class, AVAILABLE_VISIT_ID));
    }

    @Test
    void bookVisit_AlreadyBooked_ReturnsConflict() throws Exception {
        BookVisitDto dto = new BookVisitDto(PATIENT_ID);
        mockMvc.perform(put("/api/visits/{visitId}/book", BOOKED_VISIT_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict());
    }

    @Test
    void bookVisit_PastVisit_ReturnsBadRequest() throws Exception {
        BookVisitDto dto = new BookVisitDto(PATIENT_ID);
        mockMvc.perform(put("/api/visits/{visitId}/book", PAST_VISIT_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void bookVisit_MissingVisit_ReturnsNotFound() throws Exception {
        BookVisitDto dto = new BookVisitDto(PATIENT_ID);
        mockMvc.perform(put("/api/visits/{visitId}/book", MISSING_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void bookVisit_MissingPatient_ReturnsNotFoundAndKeepsVisitAvailable() throws Exception {
        BookVisitDto dto = new BookVisitDto(MISSING_ID);
        mockMvc.perform(put("/api/visits/{visitId}/book", AVAILABLE_VISIT_ID).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from visits where id = ? and patient_id is null", Integer.class, AVAILABLE_VISIT_ID));
    }

    @Test
    void deletePatient_ExistingPatient_RemovesProfileAndKeepsUser() throws Exception {
        mockMvc.perform(delete("/api/patients/{email}", "removable@mail.com"))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(0, jdbcTemplate.queryForObject(
                "select count(*) from patients where id = ?", Integer.class, 302L));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from users where id = ?", Integer.class, 107L));
    }

    @Test
    void changePassword_CorrectPassword_UpdatesUserPassword() throws Exception {
        ChangePasswordCommand command = new ChangePasswordCommand("123", "changed");
        mockMvc.perform(put("/api/patients/{email}/password", "patient@mail.com").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNoContent());
        entityManager.flush();
        assertEquals(command.newPassword(), jdbcTemplate.queryForObject(
                "select password from users where id = ?", String.class, 104L));
    }

    @Test
    void changePassword_WrongPassword_ReturnsBadRequestAndKeepsPassword() throws Exception {
        ChangePasswordCommand command = new ChangePasswordCommand("wrong", "changed");
        mockMvc.perform(put("/api/patients/{email}/password", "patient@mail.com").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));
        assertEquals("123", jdbcTemplate.queryForObject(
                "select password from users where id = ?", String.class, 104L));
    }

    @Test
    void changePassword_MissingPatient_ReturnsNotFound() throws Exception {
        ChangePasswordCommand command = new ChangePasswordCommand("123", "changed");
        mockMvc.perform(put("/api/patients/{email}/password", "missing@mail.com").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Patient not found: missing@mail.com"));
    }
}
