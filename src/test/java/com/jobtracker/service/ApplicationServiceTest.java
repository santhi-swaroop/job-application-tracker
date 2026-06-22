package com.jobtracker.service;

import com.jobtracker.dto.ApplicationRequest;
import com.jobtracker.dto.ApplicationResponse;
import com.jobtracker.entity.JobApplication;
import com.jobtracker.enums.ApplicationStatus;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private JobApplicationRepository repository;

    @InjectMocks
    private ApplicationService service;

    private JobApplication sampleEntity;
    private ApplicationRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleRequest = new ApplicationRequest();
        sampleRequest.setCompanyName("Google");
        sampleRequest.setJobTitle("Senior Software Engineer");
        sampleRequest.setJobUrl("https://careers.google.com/jobs/123");
        sampleRequest.setStatus(ApplicationStatus.APPLIED);
        sampleRequest.setAppliedDate(LocalDate.now());
        sampleRequest.setLocation("Bangalore, India");
        sampleRequest.setSalaryRange("30-40 LPA");

        sampleEntity = JobApplication.builder()
                .id(1L)
                .companyName("Google")
                .jobTitle("Senior Software Engineer")
                .jobUrl("https://careers.google.com/jobs/123")
                .status(ApplicationStatus.APPLIED)
                .appliedDate(LocalDate.now())
                .location("Bangalore, India")
                .salaryRange("30-40 LPA")
                .build();
    }

    @Test
    void create_ShouldReturnSavedApplication() {
        when(repository.save(any(JobApplication.class))).thenReturn(sampleEntity);

        ApplicationResponse response = service.create(sampleRequest);

        assertThat(response.getCompanyName()).isEqualTo("Google");
        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        verify(repository, times(1)).save(any(JobApplication.class));
    }

    @Test
    void getById_WhenExists_ShouldReturnApplication() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEntity));

        ApplicationResponse response = service.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getCompanyName()).isEqualTo("Google");
    }

    @Test
    void getById_WhenNotFound_ShouldThrowException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void delete_WhenNotFound_ShouldThrowException() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_ShouldUpdateAllFields() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEntity));
        sampleRequest.setStatus(ApplicationStatus.INTERVIEW);
        sampleRequest.setInterviewRound(2);
        when(repository.save(any())).thenReturn(sampleEntity);

        ApplicationResponse response = service.update(1L, sampleRequest);

        verify(repository).save(any(JobApplication.class));
        assertThat(response).isNotNull();
    }
}