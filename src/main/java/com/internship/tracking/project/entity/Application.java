package com.internship.tracking.project.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String role;
    private String status; // Applied, Interview, Rejected, Offer

    private LocalDateTime interviewDate;

    private String resumePath;

    private String notes;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}