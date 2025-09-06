package com.phs.service;

import com.phs.dto.AppointmentDto;

import java.util.List;

public interface AppointmentService {
    AppointmentDto bookAppointment(AppointmentDto appointmentDto);

    List<AppointmentDto> getAllAppointments();
}
