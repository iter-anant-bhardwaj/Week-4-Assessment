package com.capgemini.model.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.capgemini.dto.AppointmentDTO;
import com.capgemini.dto.DoctorDTO;
import com.capgemini.model.entity.Appointment;
import com.capgemini.model.entity.Doctor;
import com.capgemini.model.repository.AppointmentRepository;
import com.capgemini.model.repository.DoctorRepository;

@Service
public class HospitalService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private AppointmentRepository apptRepo;

    // Create Doctor
    public Object createDoctor(Doctor d) {

        if (doctorRepo.findByEmail(d.getEmail()).isPresent()) {
            return message("Email already registered");
        }

        d.setAppointments(new ArrayList<>());
        Doctor saved = doctorRepo.save(d);

        return convertToDTO(saved);
    }

    // Get All Doctors
    public List<DoctorDTO> getAllDoctors() {
        List<Doctor> list = doctorRepo.findAll();
        List<DoctorDTO> result = new ArrayList<>();

        for (Doctor d : list) {
            result.add(convertToDTO(d));
        }
        return result;
    }

    // Get Doctor
    public Object getDoctor(Integer id) {
        Optional<Doctor> d = doctorRepo.findById(id);

        if (d.isEmpty()) return message("Doctor not found");

        return convertToDTO(d.get());
    }

    // Delete Doctor
    public Map<String, String> deleteDoctor(Integer id) {
        Optional<Doctor> d = doctorRepo.findById(id);

        if (d.isEmpty()) return message("Doctor not found");

        doctorRepo.delete(d.get());
        return message("Doctor deleted");
    }

    // Create Appointment
    public Object createAppointment(Integer doctorId, Appointment appt) {

        Optional<Doctor> d = doctorRepo.findById(doctorId);

        if (d.isEmpty()) return message("Doctor not found");

        if (appt.getScheduledTime().isBefore(LocalDateTime.now())) {
            return message("Time must be future");
        }

        appt.setDoctor(d.get());
        Appointment saved = apptRepo.save(appt);

        return convertToDTO(saved);
    }

    // Get Appointments (Pagination)
    public Object getAppointments(Integer doctorId, int page, int size) {

        Page<Appointment> p = apptRepo.findByDoctorDoctorId(
                doctorId,
                PageRequest.of(page, size, Sort.by("scheduledTime").ascending())
        );

        List<AppointmentDTO> list = new ArrayList<>();

        for (Appointment a : p.getContent()) {
            list.add(convertToDTO(a));
        }

        Map<String, Object> response = new HashMap<>();
        response.put("content", list);
        response.put("pageNumber", p.getNumber());
        response.put("pageSize", p.getSize());
        response.put("totalElements", p.getTotalElements());
        response.put("totalPages", p.getTotalPages());
        response.put("last", p.isLast());

        return response;
    }

    // Pending Appointments
    public Object getPending() {
        Page<Appointment> p = apptRepo.findByStatus(
                "PENDING",
                PageRequest.of(0, 5, Sort.by("scheduledTime"))
        );

        return p.getContent();
    }

    // DTO Conversions
    private DoctorDTO convertToDTO(Doctor d) {
        DoctorDTO dto = new DoctorDTO();
        dto.setDoctorId(d.getDoctorId());
        dto.setName(d.getName());
        dto.setSpecialization(d.getSpecialization());
        dto.setEmail(d.getEmail());
        dto.setPhone(d.getPhone());
        dto.setTotalAppointments(
                d.getAppointments() == null ? 0 : d.getAppointments().size()
        );
        return dto;
    }

    private AppointmentDTO convertToDTO(Appointment a) {
        AppointmentDTO dto = new AppointmentDTO();
        dto.setAppointmentId(a.getAppointmentId());
        dto.setPatientName(a.getPatientName());
        dto.setScheduledTime(a.getScheduledTime());
        dto.setStatus(a.getStatus());
        return dto;
    }

    private Map<String, String> message(String msg) {
        Map<String, String> map = new HashMap<>();
        map.put("message", msg);
        return map;
    }
}