package com.zimmerh0.medicalclinic.controller;

import com.zimmerh0.medicalclinic.dto.visit.BookVisitDto;
import com.zimmerh0.medicalclinic.dto.visit.CreateVisitCommand;
import com.zimmerh0.medicalclinic.dto.visit.VisitDto;
import com.zimmerh0.medicalclinic.dto.visit.VisitMapper;
import com.zimmerh0.medicalclinic.service.VisitService;
import com.zimmerh0.medicalclinic.visit.Visit;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Visits", description = "Create available appointments and book visits")
@RestController
@RequestMapping("/api/visits")
@RequiredArgsConstructor
public class VisitController {

    private final VisitService visitService;
    private final VisitMapper visitMapper;

    @Operation(summary = "Create an available visit")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VisitDto createVisit(@Valid @RequestBody CreateVisitCommand command) {
        Visit visit = visitService.addVisit(command);
        return visitMapper.toDto(visit);
    }

    @Operation(summary = "Book a visit for a patient")
    @PutMapping("/{visitId}/book")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bookVisit(@PathVariable Long visitId, @Valid @RequestBody BookVisitDto dto) {
        visitService.bookVisit(visitId, dto);
    }
}
