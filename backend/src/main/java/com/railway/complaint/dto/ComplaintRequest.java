package com.railway.complaint.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ComplaintRequest {

    @NotBlank(message = "Complaint title is required")
    private String title;

    @NotBlank(message = "Complaint description is required")
    private String description;

    private String trainNumber;
    private String trainName;
    private String pnrNumber;
    private String journeyDate;
    private String coachNumber;
    private String seatNumber;
}
