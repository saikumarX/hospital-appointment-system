package com.hospital.appointment.controller;

import com.hospital.appointment.dto.AppointmentRequest;
import com.hospital.appointment.entity.Appointment;
import com.hospital.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/**
 * The API Gateway checks the JWT and then adds these headers:
 *   X-User-Id, X-User-Name (URL-encoded), X-User-Role
 * So this service trusts the gateway and never parses the token itself.
 */
@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<Appointment> book(@Valid @RequestBody AppointmentRequest request,
                                            @RequestHeader("X-User-Id") Long userId,
                                            @RequestHeader("X-User-Name") String encodedName) {
        String patientName = URLDecoder.decode(encodedName, StandardCharsets.UTF_8);
        Appointment saved = appointmentService.bookAppointment(request, userId, patientName);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Example: GET /appointments/available-slots?doctorId=1&date=2026-12-20
    @GetMapping("/available-slots")
    public List<String> availableSlots(@RequestParam Long doctorId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return appointmentService.getAvailableSlots(doctorId, date);
    }

    @GetMapping("/my")
    public List<Appointment> myAppointments(@RequestHeader("X-User-Id") Long userId) {
        return appointmentService.getMyAppointments(userId);
    }

    // ADMIN only - checked in the API Gateway
    @GetMapping
    public List<Appointment> allAppointments() {
        return appointmentService.getAllAppointments();
    }

    @PutMapping("/{id}/cancel")
    public Appointment cancel(@PathVariable Long id,
                              @RequestHeader("X-User-Id") Long userId,
                              @RequestHeader("X-User-Role") String role) {
        return appointmentService.cancelAppointment(id, userId, role);
    }
}
