package com.phs.service.impl;

import com.phs.dto.AppointmentDto;
import com.phs.mapper.AppointmentMapper;
import com.phs.model.Appointment;
import com.phs.repository.AppointmentRepository;
import com.phs.service.AppointmentService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public AppointmentDto bookAppointment(AppointmentDto appointmentDto) {
        Appointment appointment = new Appointment();
        appointment.setTitle(appointmentDto.getTitle());
        appointment.setAppointmentDate(appointmentDto.getAppointmentDate());
        appointment.setAppointmentTime(appointmentDto.getAppointmentTime());
        appointment.setLocation(appointmentDto.getLocation());
        appointment.setStatus(appointmentDto.getStatus());
        appointment.setNotes(appointmentDto.getNotes());
        appointment.setDoctorName(appointmentDto.getDoctorName());
        appointment.setHospitalLabName(appointmentDto.getHospitalLabName());
        appointment.setTestName(appointmentDto.getTestName());
        appointment.setPatientEmail(appointmentDto.getPatientEmail());
        appointment.setPatientContact(appointmentDto.getPatientContact());

        Appointment savedAppointment = appointmentRepository.save(appointment);
        return AppointmentMapper.mapToAppointmentDto(savedAppointment);
    }

    @Override
    public List<AppointmentDto> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream()
                .map(AppointmentMapper::mapToAppointmentDto)
                .collect(Collectors.toList());
    }
}