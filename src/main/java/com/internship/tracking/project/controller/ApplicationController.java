package com.internship.tracking.project.controller;

import com.internship.tracking.project.entity.Application;
import com.internship.tracking.project.entity.User;
import com.internship.tracking.project.repository.ApplicationRepository;
import com.internship.tracking.project.service.ApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;

    // Helper method to get user from request attribute set by JwtFilter
    private User getAuthenticatedUser(HttpServletRequest request) {
        return (User) request.getAttribute("user");
    }

    @PostMapping
    public Application addApplication(
            @RequestParam String companyName,
            @RequestParam String role,
            @RequestParam MultipartFile file,
            HttpServletRequest request) throws IOException {

        User user = (User) request.getAttribute("user");
        
        // Safety Check: If user is null, the Filter failed to identify you
        if (user == null) {
            throw new RuntimeException("User not authenticated. Please log in again.");
        }

        return applicationService.addApplication(user.getId(), companyName, role, file);
    }

    @GetMapping
    public List<Application> getUserApplications(HttpServletRequest request) {

        User user = (User) request.getAttribute("user");

        return applicationService.getUserApplications(user.getId());
    }

    @PutMapping("/status/{appId}")
    public Application updateStatus(@PathVariable Long appId,
                                    @RequestParam String status) {
        // Status updates usually don't need the userId if you have the appId
        return applicationService.updateStatus(appId, status);
    }

    @PutMapping("/interview/{appId}")
    public Application setInterviewDate(@PathVariable Long appId,
                                        @RequestParam String dateTime) {

        LocalDateTime interviewDate = LocalDateTime.parse(dateTime);
        return applicationService.setInterviewDate(appId, interviewDate);
    }
    

    @GetMapping("/dashboard")
    public Map<String, Long> getDashboard(HttpServletRequest request) {

        User user = (User) request.getAttribute("user");

        return applicationService.getDashboard(user.getId());
    }
    @DeleteMapping("/{appId}")
    public String deleteApplication(@PathVariable Long appId) {
        applicationService.deleteApplication(appId);
        return "Application deleted successfully";
    }
    @PutMapping("/notes/{appId}")
    public Application updateNotes(@PathVariable Long appId,
                                   @RequestParam String notes) {
        return applicationService.updateNotes(appId, notes);
    }
    @GetMapping("/resume/{appId}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long appId) throws IOException {

    	Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        Path path = Paths.get(app.getResumePath());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + path.getFileName().toString() + "\"")
                .body(resource);
    }
}