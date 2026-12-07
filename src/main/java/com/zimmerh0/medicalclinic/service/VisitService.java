package com.zimmerh0.medicalclinic.service;

import com.zimmerh0.medicalclinic.doctor.Doctor;
import com.zimmerh0.medicalclinic.dto.visit.BookVisitDto;
import com.zimmerh0.medicalclinic.dto.visit.CreateVisitCommand;
import com.zimmerh0.medicalclinic.exception.DoctorNotFoundException;
import com.zimmerh0.medicalclinic.facility.Facility;
import com.zimmerh0.medicalclinic.patient.Patient;
import com.zimmerh0.medicalclinic.repository.DoctorRepository;
import com.zimmerh0.medicalclinic.repository.PatientRepository;
import com.zimmerh0.medicalclinic.repository.VisitRepository;
import com.zimmerh0.medicalclinic.visit.Visit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitService {

    private final VisitRepository visitRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final FacilityService facilityService;

    @Transactional
    public Visit addVisit(CreateVisitCommand command) {
        log.info("Creating visit for doctor {} in facility {}", command.doctorId(), command.facilityId());
        Doctor doctor = doctorRepository.findById(command.doctorId())
                .orElseThrow(() -> new DoctorNotFoundException(command.doctorId()));
        Facility facility = facilityService.getFacilityById(command.facilityId());
        validateVisitDates(command.startDate(), command.endDate());
        validateDoctorAvailability(doctor.getId(), command.startDate(), command.endDate());
        Visit visit = new Visit(doctor, facility, command.startDate(), command.endDate());
        return visitRepository.save(visit);
    }

    @Transactional
    public void bookVisit(Long visitId, BookVisitDto dto) {
        log.info("Booking visit {} for patient {}", visitId, dto.patientId());
        Visit visit = visitRepository.findById(visitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Visit not found"));
        validateVisitAvailableForBooking(visit);
        Patient patient = patientRepository.findById(dto.patientId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        visit.setPatient(patient);
        visitRepository.save(visit);
    }

    private void validateDoctorAvailability(Long doctorId, LocalDateTime startDate, LocalDateTime endDate) {
        if (visitRepository.existsByDoctor_IdAndStartDateLessThanAndEndDateGreaterThan(doctorId, endDate, startDate)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Doctor already has a visit at this time");
        }
    }

    private void validateVisitAvailableForBooking(Visit visit) {
        if (!visit.getStartDate().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Visit is in the past");
        }
        if (visit.getPatient() != null) {
            log.warn("Booking rejected: visit {} is already booked", visit.getId());
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Visit is already booked");
        }
    }

    private void validateVisitDates(LocalDateTime startDate, LocalDateTime endDate) {
        if (!startDate.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Visit must be in the future");
        }
        if (!endDate.isAfter(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End must be after start");
        }
        if (!isQuarterHour(startDate) || !isQuarterHour(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time must be a full quarter hour");
        }
    }

    private boolean isQuarterHour(LocalDateTime dateTime) {
        return dateTime.getMinute() % 15 == 0
                && dateTime.getSecond() == 0
                && dateTime.getNano() == 0;
    }
}
