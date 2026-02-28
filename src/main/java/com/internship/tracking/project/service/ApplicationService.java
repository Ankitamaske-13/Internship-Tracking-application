package com.internship.tracking.project.service;
import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import  com.internship.tracking.project.entity.User;
import com.internship.tracking.project.entity.Application;
import com.internship.tracking.project.repository.ApplicationRepository;
import com.internship.tracking.project.repository.UserRepository;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    private final String uploadDir = "uploads/resumes/";

    public Application addApplication(Long userId, String companyName, String role, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId).orElseThrow();

        // 1. Get the actual folder on your computer where the project is
        String projectRoot = System.getProperty("user.dir");
        String uploadPath = projectRoot + File.separator + "uploads" + File.separator + "resumes";
        
        // 2. Make sure the folder exists (creates it if missing)
        File directory = new File(uploadPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 3. Create the final destination
        File destination = new File(uploadPath + File.separator + file.getOriginalFilename());
        
        // 4. Save the file
        file.transferTo(destination);

        Application app = Application.builder()
                .companyName(companyName)
                .role(role)
                .status("Applied")
                .resumePath(destination.getAbsolutePath()) // Save the full real path
                .user(user)
                .build();

        return applicationRepository.save(app);
    }

    public List<Application> getUserApplications(Long userId) {
        User user = userRepository.findById(userId).orElseThrow();
        return applicationRepository.findByUser(user);
    }
    public Application updateStatus(Long appId, String status) {
        Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setStatus(status);

        return applicationRepository.save(app);
    }
    public Application setInterviewDate(Long appId, LocalDateTime interviewDate) {
        Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setInterviewDate(interviewDate);

        return applicationRepository.save(app);
    }
    public Map<String, Long> getDashboard(Long userId) {

        User user = userRepository.findById(userId).orElseThrow();

        long total = applicationRepository.countByUser(user);
        long interviews = applicationRepository.countByUserAndStatus(user, "Interview");
        long offers = applicationRepository.countByUserAndStatus(user, "Offer");
        long rejected = applicationRepository.countByUserAndStatus(user, "Rejected");

        Map<String, Long> dashboard = new HashMap<>();
        dashboard.put("total", total);
        dashboard.put("interviews", interviews);
        dashboard.put("offers", offers);
        dashboard.put("rejected", rejected);

        return dashboard;
    }
    @Scheduled(cron = "0 0 8 * * ?") // every day 8 AM
    //@Scheduled(fixedRate = 60000)  --->for testing 
    public void sendInterviewReminders() {

        List<Application> applications = applicationRepository.findAll();

        LocalDate today = LocalDate.now();

        for (Application app : applications) {

            if (app.getInterviewDate() != null &&
                    app.getInterviewDate().toLocalDate().equals(today)) {

                String email = app.getUser().getEmail();
                emailService.sendInterviewReminder(email, app.getCompanyName());
            }
        }
    }
    public void deleteApplication(Long appId) {
        applicationRepository.deleteById(appId);
    }
    public Application updateNotes(Long appId, String notes) {

        Application app = applicationRepository.findById(appId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        app.setNotes(notes);

        return applicationRepository.save(app);
    }
}