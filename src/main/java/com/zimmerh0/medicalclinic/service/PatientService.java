package com.zimmerh0.medicalclinic.service;

import com.zimmerh0.medicalclinic.dto.patient.ChangePasswordCommand;
import com.zimmerh0.medicalclinic.dto.patient.CreatePatientDto;
import com.zimmerh0.medicalclinic.dto.patient.UpdatePatientDto;
import com.zimmerh0.medicalclinic.exception.InvalidCurrentPasswordException;
import com.zimmerh0.medicalclinic.exception.PatientAlreadyExistsException;
import com.zimmerh0.medicalclinic.exception.PatientNotFoundException;
import com.zimmerh0.medicalclinic.exception.UserNotFoundException;
import com.zimmerh0.medicalclinic.patient.Patient;
import com.zimmerh0.medicalclinic.repository.PatientRepository;
import com.zimmerh0.medicalclinic.repository.UserRepository;
import com.zimmerh0.medicalclinic.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;
    private final UserRepository userRepository;

    public Page<Patient> getAllPatients(Pageable pageable) {
        log.debug("Fetching patients: {}", pageable);
        return patientRepository.findAll(pageable);
    }

    public Patient getPatientByEmail(String email) {
        log.debug("Looking up patient by email");
        return patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

    @Transactional
    public Patient addPatient(CreatePatientDto dto) {
        log.info("Creating patient profile for user {}", dto.userId());
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new UserNotFoundException(dto.userId()));
        if (patientRepository.existsByUser_Id(user.getId())) {
            throw new PatientAlreadyExistsException(user.getEmail());
        }
        Patient patient = patientRepository.save(Patient.from(dto, user));
        log.info("Created patient with ID {}", patient.getId());
        return patient;
    }

    @Transactional
    public void deletePatientByEmail(String email) {
        log.info("Deleting patient profile");
        Patient patient = getPatientByEmail(email);
        patientRepository.delete(patient);
        log.info("Deleted patient with ID {}", patient.getId());
    }

    @Transactional
    public Patient updatePatientByEmail(String email, UpdatePatientDto dto) {
        log.info("Updating patient details");
        Patient patient = getPatientByEmail(email);
        patient.update(dto);
        Patient updatedPatient = patientRepository.save(patient);
        log.info("Updated patient with ID {}", updatedPatient.getId());
        return updatedPatient;
    }

    @Transactional
    public void changePassword(String email, ChangePasswordCommand command) {
        log.info("Processing patient password change");
        User user = getPatientByEmail(email).getUser();
        if (!user.getPassword().equals(command.currentPassword())) {
            throw new InvalidCurrentPasswordException();
        }
        user.changePassword(command.newPassword());
        userRepository.save(user);
        log.info("Changed password for user with ID {}", user.getId());
    }
}
