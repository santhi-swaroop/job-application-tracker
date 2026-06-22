package com.jobtracker.service;

import com.jobtracker.dto.DashboardStats;
import com.jobtracker.enums.ApplicationStatus;
import com.jobtracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final JobApplicationRepository repository;

    @Cacheable(value = "dashboardStats", key = "'global'")
    public DashboardStats getStats() {
        log.info("Computing dashboard stats (cache miss - querying DB)");

        long total = repository.count();
        long offers = repository.countByStatus(ApplicationStatus.OFFER);
        long rejected = repository.countByStatus(ApplicationStatus.REJECTED);
        long withdrawn = repository.countByStatus(ApplicationStatus.WITHDRAWN);
        long active = total - rejected - withdrawn;

        // Status breakdown
        List<Object[]> statusCounts = repository.countGroupedByStatus();
        Map<String, Long> byStatus = statusCounts.stream()
                .collect(Collectors.toMap(
                        row -> row[0].toString(),
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        // Top companies
        List<Object[]> topCompanies = repository.findTopCompaniesByApplicationCount();
        Map<String, Long> companiesMap = topCompanies.stream()
                .limit(5)
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        return DashboardStats.builder()
                .totalApplications(total)
                .activeApplications(active)
                .offersReceived(offers)
                .rejections(rejected)
                .applicationsByStatus(byStatus)
                .topCompaniesByApplications(companiesMap)
                .build();
    }
}