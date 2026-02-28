package com.internship.tracking.project.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.internship.tracking.project.entity.User;
import com.internship.tracking.project.service.ApplicationService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
public class ViewController {
	
	@Autowired
    private ApplicationService applicationService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }


    @GetMapping("/add-application-ui")
    public String addApplicationPage() {
        return "add-application";
    }
    @GetMapping("/dashboard-ui")
    public String dashboardPage(Model model, HttpServletRequest request) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", 0L);
        stats.put("interviews", 0L);
        stats.put("offers", 0L);
        stats.put("rejected", 0L);

        model.addAttribute("dashboard", stats);
        return "dashboard";
    }
    
}