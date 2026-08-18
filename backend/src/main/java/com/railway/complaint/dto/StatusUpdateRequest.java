package com.railway.complaint.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status;

    private String assignedDepartment;

    @JsonAlias({"note", "remark", "resolutionNote"})
    private String adminRemark;

    private String priority;
    private String department;
}
