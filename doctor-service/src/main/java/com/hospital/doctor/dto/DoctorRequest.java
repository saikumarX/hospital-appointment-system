package com.hospital.doctor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/** What the admin sends when adding a doctor. Validated with @Valid in the controller. */
public record DoctorRequest(
        @NotBlank(message = "Doctor name is required") String name,
        @NotBlank(message = "Specialization is required") String specialization,
        @Positive(message = "Fee must be greater than 0") double fee,
        @PositiveOrZero(message = "Experience cannot be negative") int experienceYears) {
}
