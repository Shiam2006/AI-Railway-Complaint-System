package com.railway.complaint.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatusHistoryDto {
    private Long id;
    private String oldStatus;
    private String newStatus;
    private String changedBy;
    private String remark;
    private LocalDateTime createdAt;
}
