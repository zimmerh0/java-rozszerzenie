package com.zimmerh0.medicalclinic.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "MedicalClinic API",
                version = "1.0",
                description = "Clinic API for managing users, "
                        + "patients, doctors, facilities and visits"
        )
)
public class OpenApiConfig {
}
