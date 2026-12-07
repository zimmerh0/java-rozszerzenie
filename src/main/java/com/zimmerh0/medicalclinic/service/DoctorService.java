package com.zimmerh0.medicalclinic.service;

import com.zimmerh0.medicalclinic.doctor.Doctor;
import com.zimmerh0.medicalclinic.dto.doctor.CreateDoctorDto;
import com.zimmerh0.medicalclinic.exception.DoctorAlreadyExistsException;
import com.zimmerh0.medicalclinic.exception.DoctorNotFoundException;
import com.zimmerh0.medicalclinic.exception.UserNotFoundException;
import com.zimmerh0.medicalclinic.facility.Facility;
import com.zimmerh0.medicalclinic.repository.DoctorRepository;
import com.zimmerh0.medicalclinic.repository.UserRepository;
import com.zimmerh0.medicalclinic.user.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final FacilityService facilityService;

    @Transactional(readOnly = true)
    public Page<Doctor> getAllDoctors(Pageable pageable) {
        log.debug("Fetching doctors: {}", pageable);
        Page<Doctor> doctors = doctorRepository.findAll(pageable);
        if (doctors.hasContent()) {
            List<Long> doctorIds = doctors.getContent().stream().map(Doctor::getId).toList();
            doctorRepository.findAllWithFacilitiesByIdIn(doctorIds);
        }
        return doctors;
    }

    public Doctor getDoctorById(Long id) {
        log.debug("Fetching doctor with ID {}", id);
        return doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException(id));
    }

    @Transactional
    public Doctor addDoctor(CreateDoctorDto dto) {
        log.info("Creating doctor profile for user {}", dto.userId());
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new UserNotFoundException(dto.userId()));
        if (doctorRepository.existsByUserId(user.getId())) {
            throw new DoctorAlreadyExistsException(user.getId());
        }
        return doctorRepository.save(Doctor.from(dto, user));
    }

    @Transactional
    public void assignFacility(Long doctorId, Long facilityId) {
        log.info("Assigning facility {} to doctor {}", facilityId, doctorId);
        Doctor doctor = getDoctorById(doctorId);
        Facility facility = facilityService.getFacilityById(facilityId);
        doctor.addFacility(facility);
        doctorRepository.save(doctor);
    }
}
