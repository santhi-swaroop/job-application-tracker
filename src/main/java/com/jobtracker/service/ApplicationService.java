package com.jobtracker.service;

import com.jobtracker.dto.ApplicationRequest;
import com.jobtracker.dto.ApplicationResponse;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.enums.ApplicationStatus;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final JobApplicationRepository repository;

    @Transactional
    @CacheEvict(value = {"applications", "dashboardStats"}, allEntries = true)
    public ApplicationResponse create(ApplicationRequest request) {
        log.info("Creating new application for company: {}", request.getCompanyName());
        JobApplication entity = mapToEntity(request);
        return mapToResponse(repository.save(entity));
    }

    @Cacheable(value = "applications", key = "#id")
    public ApplicationResponse getById(Long id) {
        log.info("Fetching application id: {} (cache miss)", id);
        return repository.findById(id)
                .map(this::mapToResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    public Page<ApplicationResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::mapToResponse);
    }

    public Page<ApplicationResponse> getByStatus(ApplicationStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable).map(this::mapToResponse);
    }

    public Page<ApplicationResponse> searchByCompany(String companyName, Pageable pageable) {
        return repository.findByCompanyNameContainingIgnoreCase(companyName, pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    @CacheEvict(value = {"applications", "dashboardStats"}, allEntries = true)
    public ApplicationResponse update(Long id, ApplicationRequest request) {
        log.info("Updating application id: {}", id);
        JobApplication existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));

        existing.setCompanyName(request.getCompanyName());
        existing.setJobTitle(request.getJobTitle());
        existing.setJobUrl(request.getJobUrl());
        existing.setStatus(request.getStatus());
        existing.setAppliedDate(request.getAppliedDate());
        existing.setLocation(request.getLocation());
        existing.setSalaryRange(request.getSalaryRange());
        existing.setNotes(request.getNotes());
        existing.setInterviewRound(request.getInterviewRound());

        return mapToResponse(repository.save(existing));
    }

    @Transactional
    @CacheEvict(value = {"applications", "dashboardStats"}, allEntries = true)
    public void delete(Long id) {
        log.info("Deleting application id: {}", id);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Application not found with id: " + id);
        }
        repository.deleteById(id);
    }

    // --- Mappers ---
    private JobApplication mapToEntity(ApplicationRequest req) {
        return JobApplication.builder()
                .companyName(req.getCompanyName())
                .jobTitle(req.getJobTitle())
                .jobUrl(req.getJobUrl())
                .status(req.getStatus())
                .appliedDate(req.getAppliedDate())
                .location(req.getLocation())
                .salaryRange(req.getSalaryRange())
                .notes(req.getNotes())
                .interviewRound(req.getInterviewRound())
                .build();
    }

    private ApplicationResponse mapToResponse(JobApplication entity) {
        return ApplicationResponse.builder()
                .id(entity.getId())
                .companyName(entity.getCompanyName())
                .jobTitle(entity.getJobTitle())
                .jobUrl(entity.getJobUrl())
                .status(entity.getStatus())
                .appliedDate(entity.getAppliedDate())
                .location(entity.getLocation())
                .salaryRange(entity.getSalaryRange())
                .notes(entity.getNotes())
                .interviewRound(entity.getInterviewRound())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}