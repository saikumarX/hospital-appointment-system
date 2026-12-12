package com.hospital.appointment.dto;

/** The doctor details we receive from doctor-service (through OpenFeign). */
public record DoctorDto(Long id, String name, String specialization, double fee, int experienceYears) {
}
