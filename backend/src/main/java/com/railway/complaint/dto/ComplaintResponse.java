package com.railway.complaint.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintResponse {

    private Long id;

    @JsonProperty("trackingNumber")
    private String trackingNumber;

    public String getComplaintNumber() {
        return trackingNumber;
    }

    private String title;
    private String description;
    private String trainNumber;
    private String trainName;
    private String pnrNumber;
    private String journeyDate;
    private String coachNumber;
    private String seatNumber;

    // AI Classification Fields
    private String category;
    private String priority;
    private String department;

    @JsonProperty("confidenceScore")
    private Double confidenceScore;

    // Status & Assignment
    private String status;
    private String assignedDepartment;
    private String adminRemark;

    public String getResolutionNote() {
        return adminRemark;
    }

    // Passenger info
    private Long passengerId;
    private String passengerName;
    private String passengerEmail;
    private String passengerPhone;

    private List<StatusHistoryDto> statusHistory;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
