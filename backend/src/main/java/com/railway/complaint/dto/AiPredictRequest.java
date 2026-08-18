package com.railway.complaint.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiPredictRequest {

    private String complaint;
    private String title;
    private String description;

    public String getText() {
        if (complaint != null && !complaint.isBlank()) {
            return complaint;
        }
        return ((title != null ? title : "") + " " + (description != null ? description : "")).trim();
    }
}
