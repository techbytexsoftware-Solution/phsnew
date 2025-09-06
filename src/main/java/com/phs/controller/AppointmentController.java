package com.phs.controller;

import com.phs.dto.AppointmentDto;
import com.phs.service.AppointmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    //http://localhost:8080/api/v1/appointment/book
    @PostMapping("/book")
    public ResponseEntity<AppointmentDto> bookAppointment(@RequestBody AppointmentDto appointmentDto) {
        AppointmentDto savedAppointment = appointmentService.bookAppointment(appointmentDto);
        return new ResponseEntity<>(savedAppointment, HttpStatus.CREATED);
    }

    //http://localhost:8080/api/v1/appointment/showallappointments
    @GetMapping("/showallappointments")
    public ResponseEntity<?> showAllAppointments() {
        List<AppointmentDto> appointmentDtos = appointmentService.getAllAppointments();
        if (appointmentDtos.isEmpty()) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.ok().body(appointmentDtos);
        }
    }


}
