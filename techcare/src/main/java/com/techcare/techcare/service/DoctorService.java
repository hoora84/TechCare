
package com.techcare.techcare.service;

import com.techcare.techcare.entity.Doctor;
import com.techcare.techcare.repository.DoctorRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(
            DoctorRepository doctorRepository,
            PasswordEncoder passwordEncoder) {

        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Doctor saveDoctor(Doctor doctor, String rawPassword) {

        if (doctorRepository.existsByDoctorId(doctor.getDoctorId())) {
            throw new IllegalArgumentException(
                    "This Doctor ID already exists.");
        }

        if (doctorRepository.existsByEmailAddress(
                doctor.getEmailAddress())) {
            throw new IllegalArgumentException(
                    "This email address is already registered.");
        }

        if (doctorRepository.existsByUsername(doctor.getUsername())) {
            throw new IllegalArgumentException(
                    "This username is already taken.");
        }

        doctor.setPasswordHash(
                passwordEncoder.encode(rawPassword));

        return doctorRepository.save(doctor);
    }

    public java.util.List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long id) {
    return doctorRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                    "Doctor not found with ID: " + id));
}
}
