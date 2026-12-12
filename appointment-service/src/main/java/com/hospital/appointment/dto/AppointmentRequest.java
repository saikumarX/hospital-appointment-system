package com.hospital.appointment.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * What the patient sends to book. Example:
 * {"doctorId": 1, "appointmentDate": "2026-12-20", "timeSlot": "10:30"}
 * The patient's id and name come from the JWT (the gateway adds them as headers).
 */
public record AppointmentRequest(
        @NotNull(message = "Doctor is required") Long doctorId,
        @NotNull(message = "Date is required")
        @FutureOrPresent(message = "You cannot book an appointment in the past") LocalDate appointmentDate,
        @NotBlank(message = "Time slot is required") String timeSlot) {
}
