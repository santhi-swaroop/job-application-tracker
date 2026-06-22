package com.jobtracker.dto;

import com.jobtracker.enums.ApplicationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ApplicationRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Job URL is required")
    private String jobUrl;

    @NotNull(message = "Status is required")
    private ApplicationStatus status;

    private LocalDate appliedDate;
    private String location;
    private String salaryRange;
    private String notes;
    private Integer interviewRound;
}