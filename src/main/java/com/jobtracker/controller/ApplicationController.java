package com.jobtracker.controller;

import com.jobtracker.dto.ApplicationRequest;
import com.jobtracker.dto.ApplicationResponse;
import com.jobtracker.enums.ApplicationStatus;
import com.jobtracker.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Manage job applications")
public class ApplicationController {

    private final ApplicationService service;

    @PostMapping
    @Operation(summary = "Add a new job application")
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get application by ID (Redis cached)")
    public ResponseEntity<ApplicationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    @Operation(summary = "Get all applications with pagination")
    public ResponseEntity<Page<ApplicationResponse>> getAll(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Filter applications by status")
    public ResponseEntity<Page<ApplicationResponse>> getByStatus(
            @PathVariable ApplicationStatus status,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.getByStatus(status, pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search applications by company name")
    public ResponseEntity<Page<ApplicationResponse>> search(
            @RequestParam String company,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(service.searchByCompany(company, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an application (also updates status / interview round)")
    public ResponseEntity<ApplicationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an application")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}