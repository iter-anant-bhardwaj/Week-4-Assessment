package com.capgemini.controller;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.capgemini.model.entity.Appointment;
import com.capgemini.model.entity.Doctor;
import com.capgemini.model.service.HospitalService;

@RestController
//@RequestMapping("/api")
public class HospitalController {

    @Autowired
    private HospitalService service;

    @PostMapping("/doctors")
    public Object createDoctor(@RequestBody Doctor d) {
        return service.createDoctor(d);
    }

    @GetMapping("/doctors")
    public Object getAllDoctors() {
        return service.getAllDoctors();
    }

    @GetMapping("/doctors/{id}")
    public Object getDoctor(@PathVariable Integer id) {
        return service.getDoctor(id);
    }

    @DeleteMapping("/doctors/{id}")
    public Object deleteDoctor(@PathVariable Integer id) {
        return service.deleteDoctor(id);
    }

    @PostMapping("/doctors/{id}/appointments")
    public Object createAppointment(@PathVariable Integer id,
                                    @RequestBody Appointment appt) {
        return service.createAppointment(id, appt);
    }

    @GetMapping("/doctors/{id}/appointments")
    public Object getAppointments(@PathVariable Integer id,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "5") int size) {
        return service.getAppointments(id, page, size);
    }

    @GetMapping("/appointments/pending")
    public Object pending() {
        return service.getPending();
    }
}