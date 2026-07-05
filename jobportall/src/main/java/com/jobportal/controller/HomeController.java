package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/")
    public String home(Model model, 
                      @RequestParam(required = false) String keyword,
                      @RequestParam(required = false) String location,
                      @RequestParam(required = false) String jobType,
                      @RequestParam(required = false) String category) {
        
        List<Job> jobs;
        
        if (keyword != null || location != null || jobType != null || category != null) {
            if (keyword != null && !keyword.trim().isEmpty()) {
                jobs = jobService.searchJobs(keyword);
            } else {
                jobs = jobService.filterJobs(location, jobType, category);
            }
        } else {
            jobs = jobService.getAllActiveJobs();
        }
        
        model.addAttribute("jobs", jobs);
        model.addAttribute("categories", jobService.getAllCategories());
        model.addAttribute("jobTypes", jobService.getAllJobTypes());
        model.addAttribute("experienceLevels", jobService.getAllExperienceLevels());
        
        // Add current user if authenticated
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        
        return "home";
    }
    
    @GetMapping("/about")
    public String about(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        return "about";
    }
    
    @GetMapping("/contact")
    public String contact(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        return "contact";
    }
}