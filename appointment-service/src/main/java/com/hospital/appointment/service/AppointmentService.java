package com.hospital.appointment.service;

import com.hospital.appointment.client.DoctorClient;
import com.hospital.appointment.dto.AppointmentRequest;
import com.hospital.appointment.dto.DoctorDto;
import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.entity.AppointmentStatus;
import com.hospital.appointment.repository.AppointmentRepository;
import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorClient doctorClient;

    public AppointmentService(AppointmentRepository appointmentRepository, DoctorClient doctorClient) {
        this.appointmentRepository = appointmentRepository;
        this.doctorClient = doctorClient;
    }

    /**
     * Business rules:
     * 1. The time slot must be one of our fixed slots.
     * 2. The doctor must exist (checked in doctor-service through OpenFeign).
     * 3. No double booking: same doctor + date + slot cannot be BOOKED twice.
     */
    public Appointment bookAppointment(AppointmentRequest request, Long patientId, String patientName) {

        // Rule 1: valid slot
        if (!TimeSlots.ALL.contains(request.timeSlot())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid time slot: " + request.timeSlot());
        }

        // Rule 2: doctor must exist (inter-service call)
        DoctorDto doctor = fetchDoctor(request.doctorId());

        // Rule 3: no double booking
        boolean alreadyBooked = appointmentRepository.existsByDoctorIdAndAppointmentDateAndTimeSlotAndStatus(
                doctor.id(), request.appointmentDate(), request.timeSlot(), AppointmentStatus.BOOKED);
        if (alreadyBooked) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This slot is already booked. Please choose another time.");
        }

        Appointment appointment = new Appointment();
        appointment.setDoctorId(doctor.id());
        appointment.setDoctorName(doctor.name());
        appointment.setSpecialization(doctor.specialization());
        appointment.setFee(doctor.fee());
        appointment.setPatientId(patientId);
        appointment.setPatientName(patientName);
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setTimeSlot(request.timeSlot());
        appointment.setStatus(AppointmentStatus.BOOKED);
        appointment.setCreatedAt(LocalDateTime.now());

        return appointmentRepository.save(appointment);
    }

    /** Returns the slots that are still free for a doctor on a date. */
    public List<String> getAvailableSlots(Long doctorId, LocalDate date) {
        Set<String> bookedSlots = appointmentRepository
                .findByDoctorIdAndAppointmentDateAndStatus(doctorId, date, AppointmentStatus.BOOKED)
                .stream()
                .map(Appointment::getTimeSlot)
                .collect(Collectors.toSet());

        return TimeSlots.ALL.stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .toList();
    }

    public List<Appointment> getMyAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByAppointmentDateDescTimeSlotAsc(patientId);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAllByOrderByAppointmentDateDescTimeSlotAsc();
    }

    /** A patient can cancel only their own appointment; an ADMIN can cancel any. */
    public Appointment cancelAppointment(Long appointmentId, Long userId, String role) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Appointment not found with id " + appointmentId));

        boolean isAdmin = "ADMIN".equals(role);
        if (!isAdmin && !appointment.getPatientId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can cancel only your own appointments");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This appointment is already cancelled");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);   // the slot becomes free again
        return appointmentRepository.save(appointment);
    }

    private DoctorDto fetchDoctor(Long doctorId) {
        try {
            return doctorClient.getDoctorById(doctorId);
        } catch (FeignException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found with id " + doctorId);
        } catch (FeignException ex) {
            // doctor-service is down or not registered in Eureka
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Doctor service is not available right now. Please try again later.");
        }
    }
}
