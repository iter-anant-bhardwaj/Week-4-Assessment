package com.capgemini.model.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.capgemini.model.entity.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Integer> {

    Page<Appointment> findByDoctorDoctorId(Integer doctorId, Pageable pageable);

    Page<Appointment> findByStatus(String status, Pageable pageable);
}
