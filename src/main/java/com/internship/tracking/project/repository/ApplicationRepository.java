package com.internship.tracking.project.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.internship.tracking.project.entity.Application;
import com.internship.tracking.project.entity.User;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUser(User user);
    long countByUser(User user);

    long countByUserAndStatus(User user, String status);
}