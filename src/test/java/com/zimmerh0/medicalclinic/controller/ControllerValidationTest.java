package com.zimmerh0.medicalclinic.controller;

import com.zimmerh0.medicalclinic.dto.doctor.CreateDoctorDto;
import com.zimmerh0.medicalclinic.dto.facility.CreateFacilityDto;
import com.zimmerh0.medicalclinic.dto.patient.ChangePasswordCommand;
import com.zimmerh0.medicalclinic.dto.patient.CreatePatientDto;
import com.zimmerh0.medicalclinic.dto.user.CreateUserCommand;
import com.zimmerh0.medicalclinic.dto.user.UpdateUserCommand;
import com.zimmerh0.medicalclinic.dto.visit.BookVisitDto;
import com.zimmerh0.medicalclinic.dto.visit.CreateVisitCommand;
import com.zimmerh0.medicalclinic.service.DoctorService;
import com.zimmerh0.medicalclinic.service.FacilityService;
import com.zimmerh0.medicalclinic.service.PatientService;
import com.zimmerh0.medicalclinic.service.UserService;
import com.zimmerh0.medicalclinic.service.VisitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Stream;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ControllerValidationTest {

    private static final LocalDateTime START = LocalDateTime.of(2099, 1, 1, 10, 0);

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private UserService userService;
    @MockitoBean
    private PatientService patientService;
    @MockitoBean
    private DoctorService doctorService;
    @MockitoBean
    private FacilityService facilityService;
    @MockitoBean
    private VisitService visitService;

    @ParameterizedTest
    @MethodSource("invalidUsers")
    void createUser_InvalidRequest_ReturnsBadRequest(CreateUserCommand command) throws Exception {
        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void updateUser_MissingFields_ReturnsBadRequest() throws Exception {
        UpdateUserCommand command = new UpdateUserCommand(null, null);
        mockMvc.perform(put("/api/users/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @MethodSource("invalidDoctors")
    void createDoctor_InvalidRequest_ReturnsBadRequest(CreateDoctorDto dto) throws Exception {
        mockMvc.perform(post("/api/doctors").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(doctorService);
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    void assignFacility_InvalidFacilityId_ReturnsBadRequest(long facilityId) throws Exception {
        mockMvc.perform(put("/api/doctors/{doctorId}/facilities/{facilityId}", 1L, facilityId))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(doctorService);
    }

    @Test
    void createFacility_BlankCity_ReturnsBadRequest() throws Exception {
        CreateFacilityDto dto = new CreateFacilityDto("Clinic", " ", "00-001", "Test Street", "1");
        mockMvc.perform(post("/api/facilities").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(facilityService);
    }

    @Test
    void createPatient_MissingUserId_ReturnsBadRequest() throws Exception {
        CreatePatientDto dto = new CreatePatientDto(null, "ABC123", "Anne", "Smith",
                "123456789", LocalDate.of(2000, 1, 2));
        mockMvc.perform(post("/api/patients").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(patientService);
    }

    @ParameterizedTest
    @MethodSource("invalidVisits")
    void createVisit_InvalidRequest_ReturnsBadRequest(CreateVisitCommand command) throws Exception {
        mockMvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(visitService);
    }

    @ParameterizedTest
    @MethodSource("invalidBookings")
    void bookVisit_InvalidPatientId_ReturnsBadRequest(BookVisitDto dto) throws Exception {
        mockMvc.perform(put("/api/visits/{visitId}/book", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(visitService);
    }

    @Test
    void changePassword_BlankNewPassword_ReturnsBadRequest() throws Exception {
        ChangePasswordCommand command = new ChangePasswordCommand("123", " ");
        mockMvc.perform(put("/api/patients/{email}/password", "anne@mail.com").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(patientService);
    }

    static Stream<CreateUserCommand> invalidUsers() {
        return Stream.of(new CreateUserCommand("invalid-email", "123"), new CreateUserCommand("anne@mail.com", " "));
    }

    static Stream<CreateDoctorDto> invalidDoctors() {
        return Stream.of(new CreateDoctorDto(1L, "Anne", "Smith", " "),
                new CreateDoctorDto(0L, "Anne", "Smith", "Dentist"));
    }

    static Stream<CreateVisitCommand> invalidVisits() {
        return Stream.of(new CreateVisitCommand(null, null, null, null),
                new CreateVisitCommand(0L, 1L, START, START.plusMinutes(30)),
                new CreateVisitCommand(1L, 1L, START, null));
    }

    static Stream<BookVisitDto> invalidBookings() {
        return Stream.of(new BookVisitDto(null), new BookVisitDto(-1L));
    }
}
