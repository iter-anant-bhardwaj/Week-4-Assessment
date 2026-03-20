package com.capgemini.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AppointmentDTO {
    private Integer appointmentId;
    private String patientName;
    private LocalDateTime scheduledTime;
    private String status;
}
