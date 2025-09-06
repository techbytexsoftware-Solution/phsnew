package com.phs.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class AppointmentDto {
    private Long id;
    private String title;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private String location;
    private String status;
    private String notes;
    private String doctorName;
    private String hospitalLabName;
    private String testName;
    private String patientEmail;
    private String patientContact;
}
