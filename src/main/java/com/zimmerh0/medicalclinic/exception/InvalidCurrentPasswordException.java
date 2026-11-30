package com.zimmerh0.medicalclinic.exception;

import org.springframework.http.HttpStatus;

public class InvalidCurrentPasswordException extends MedicalClinicException {

    public InvalidCurrentPasswordException() {
        super("Current password is incorrect", HttpStatus.BAD_REQUEST);
    }
}
