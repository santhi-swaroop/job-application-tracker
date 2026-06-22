package com.jobtracker.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
@Builder
public class DashboardStats implements Serializable {
    private long totalApplications;
    private long activeApplications;
    private long offersReceived;
    private long rejections;
    private Map<String, Long> applicationsByStatus;
    private Map<String, Long> topCompaniesByApplications;
}