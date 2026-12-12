package com.hospital.doctor.config;

import com.hospital.doctor.entity.Doctor;
import com.hospital.doctor.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Adds a few sample doctors the first time the app starts (only if the table is empty). */
@Component
public class DataLoader implements CommandLineRunner {

    private final DoctorRepository doctorRepository;

    public DataLoader(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    public void run(String... args) {
        if (doctorRepository.count() == 0) {
            doctorRepository.saveAll(List.of(
                    new Doctor("Dr. Ananya Rao", "Cardiologist", 800, 12),
                    new Doctor("Dr. Rahul Verma", "Dermatologist", 500, 7),
                    new Doctor("Dr. Priya Sharma", "Pediatrician", 600, 9),
                    new Doctor("Dr. Arjun Nair", "Orthopedic", 700, 15)
            ));
        }
    }
}
