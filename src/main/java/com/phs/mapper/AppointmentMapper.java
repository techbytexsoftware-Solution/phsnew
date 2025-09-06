package com.phs.mapper;

import com.phs.dto.AppointmentDto;
import com.phs.model.Appointment;

public class AppointmentMapper {
    public static AppointmentDto mapToAppointmentDto(Appointment appointment) {
        AppointmentDto dto = new AppointmentDto();
        dto.setId(appointment.getId());
        dto.setTitle(appointment.getTitle());
        dto.setAppointmentDate(appointment.getAppointmentDate());
        dto.setAppointmentTime(appointment.getAppointmentTime());
        dto.setLocation(appointment.getLocation());
        dto.setStatus(appointment.getStatus());
        dto.setNotes(appointment.getNotes());
        dto.setDoctorName(appointment.getDoctorName());
        dto.setHospitalLabName(appointment.getHospitalLabName());
        dto.setTestName(appointment.getTestName());
        dto.setPatientEmail(appointment.getPatientEmail());
        dto.setPatientContact(appointment.getPatientContact());
        return dto;
    }
}
