package com.hospital.appointment.client;

import com.hospital.appointment.dto.DoctorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * OpenFeign client: we only write this interface, Spring generates the HTTP code.
 * "doctor-service" is looked up in Eureka and load-balanced automatically - no hard-coded URL.
 */
@FeignClient(name = "doctor-service")
public interface DoctorClient {

    @GetMapping("/doctors/{id}")
    DoctorDto getDoctorById(@PathVariable("id") Long id);
}
