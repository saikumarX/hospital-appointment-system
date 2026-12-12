package com.hospital.appointment.repository;

import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Used for the "no double booking" rule
    boolean existsByDoctorIdAndAppointmentDateAndTimeSlotAndStatus(
            Long doctorId, LocalDate appointmentDate, String timeSlot, AppointmentStatus status);

    // Used to show which slots are still free
    List<Appointment> findByDoctorIdAndAppointmentDateAndStatus(
            Long doctorId, LocalDate appointmentDate, AppointmentStatus status);

    List<Appointment> findByPatientIdOrderByAppointmentDateDescTimeSlotAsc(Long patientId);

    List<Appointment> findAllByOrderByAppointmentDateDescTimeSlotAsc();
}
