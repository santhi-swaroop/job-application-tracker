package com.jobtracker.dto;

import com.jobtracker.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class ApplicationResponse {
    private Long id;
    private String companyName;
    private String jobTitle;
    private String jobUrl;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private String location;
    private String salaryRange;
    private String notes;
    private Integer interviewRound;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}