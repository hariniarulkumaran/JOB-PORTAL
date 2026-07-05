package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/jobs")
public class JobController {
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ApplicationService applicationService;
    
    @GetMapping
    public String listJobs(Model model,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String location,
                          @RequestParam(required = false) String jobType,
                          @RequestParam(required = false) String category) {
        
        model.addAttribute("jobs", jobService.getAllActiveJobs());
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
        
        return "jobs/list";
    }
    
    @GetMapping("/{id}")
    public String viewJob(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Job job = jobService.getJobById(id);
            jobService.incrementJobViews(id);
            
            model.addAttribute("job", job);
            model.addAttribute("categories", jobService.getAllCategories());
            model.addAttribute("jobTypes", jobService.getAllJobTypes());
            model.addAttribute("experienceLevels", jobService.getAllExperienceLevels());
            
            // Check if user has already applied
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                try {
                    User currentUser = userService.findByEmail(auth.getName());
                    model.addAttribute("currentUser", currentUser);
                    
                    if (currentUser.getRole() == com.jobportal.model.Role.JOB_SEEKER) {
                        boolean hasApplied = applicationService.hasUserAppliedForJob(job, currentUser);
                        model.addAttribute("hasApplied", hasApplied);
                    }
                } catch (Exception e) {
                    // User not found, ignore
                }
            }
            
            return "jobs/view";
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Job not found");
            return "redirect:/jobs";
        }
    }
    
    @GetMapping("/post")
    public String postJobForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        
        model.addAttribute("job", new Job());
        model.addAttribute("categories", jobService.getAllCategories());
        model.addAttribute("jobTypes", jobService.getAllJobTypes());
        model.addAttribute("experienceLevels", jobService.getAllExperienceLevels());
        
        return "jobs/post";
    }
    
    @PostMapping("/post")
    public String postJob(@ModelAttribute Job job,
                         @RequestParam(required = false) LocalDate applicationDeadline,
                         RedirectAttributes redirectAttributes) {
        
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User employer = userService.findByEmail(auth.getName());
            
            jobService.createJob(
                job.getTitle(),
                job.getLocation(),
                job.getJobType(),
                job.getDescription(),
                job.getRequirements(),
                job.getSalaryRange(),
                job.getExperienceLevel(),
                job.getCategory(),
                applicationDeadline,
                employer
            );
            
            redirectAttributes.addFlashAttribute("success", "Job posted successfully!");
            return "redirect:/jobs/my-jobs";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to post job: " + e.getMessage());
            return "redirect:/jobs/post";
        }
    }
    
    @GetMapping("/my-jobs")
    public String myJobs(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
                model.addAttribute("jobs", jobService.getJobsByEmployer(currentUser));
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        
        return "jobs/my-jobs";
    }
    
    @GetMapping("/{id}/edit")
    public String editJobForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Job job = jobService.getJobById(id);
            model.addAttribute("job", job);
            model.addAttribute("categories", jobService.getAllCategories());
            model.addAttribute("jobTypes", jobService.getAllJobTypes());
            model.addAttribute("experienceLevels", jobService.getAllExperienceLevels());
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                try {
                    User currentUser = userService.findByEmail(auth.getName());
                    model.addAttribute("currentUser", currentUser);
                } catch (Exception e) {
                    // User not found, ignore
                }
            }
            
            return "jobs/edit";
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Job not found");
            return "redirect:/jobs/my-jobs";
        }
    }
    
    @PostMapping("/{id}/edit")
    public String updateJob(@PathVariable Long id,
                           @ModelAttribute Job job,
                           @RequestParam(required = false) LocalDate applicationDeadline,
                           @RequestParam(required = false) boolean active,
                           RedirectAttributes redirectAttributes) {
        
        try {
            jobService.updateJob(
                id,
                job.getTitle(),
                job.getLocation(),
                job.getJobType(),
                job.getDescription(),
                job.getRequirements(),
                job.getSalaryRange(),
                job.getExperienceLevel(),
                job.getCategory(),
                applicationDeadline,
                active
            );
            
            redirectAttributes.addFlashAttribute("success", "Job updated successfully!");
            return "redirect:/jobs/my-jobs";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update job: " + e.getMessage());
            return "redirect:/jobs/" + id + "/edit";
        }
    }
    
    @PostMapping("/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("success", "Job deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete job: " + e.getMessage());
        }
        return "redirect:/jobs/my-jobs";
    }
}