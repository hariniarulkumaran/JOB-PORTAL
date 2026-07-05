package com.jobportal.controller;

import com.jobportal.model.Application;
import com.jobportal.model.ApplicationStatus;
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

@Controller
@RequestMapping("/applications")
public class ApplicationController {
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/my-applications")
    public String myApplications(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            try {
                User currentUser = userService.findByEmail(auth.getName());
                model.addAttribute("currentUser", currentUser);
                model.addAttribute("applications", applicationService.getApplicationsByApplicant(currentUser));
            } catch (Exception e) {
                // User not found, ignore
            }
        }
        
        return "applications/my-applications";
    }
    
    @GetMapping("/job/{jobId}")
    public String viewJobApplications(@PathVariable Long jobId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Job job = jobService.getJobById(jobId);
            model.addAttribute("job", job);
            model.addAttribute("applications", applicationService.getApplicationsByJob(job));
            
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                try {
                    User currentUser = userService.findByEmail(auth.getName());
                    model.addAttribute("currentUser", currentUser);
                } catch (Exception e) {
                    // User not found, ignore
                }
            }
            
            return "applications/job-applications";
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", "Job not found");
            return "redirect:/jobs/my-jobs";
        }
    }
    
    @PostMapping("/apply/{jobId}")
    public String applyForJob(@PathVariable Long jobId,
                             @RequestParam String coverLetter,
                             @RequestParam(required = false) String resume,
                             RedirectAttributes redirectAttributes) {
        
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User applicant = userService.findByEmail(auth.getName());
            Job job = jobService.getJobById(jobId);
            
            applicationService.applyForJob(coverLetter, resume, job, applicant);
            
            redirectAttributes.addFlashAttribute("success", "Application submitted successfully!");
            return "redirect:/applications/my-applications";
            
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/jobs/" + jobId;
        }
    }
    
    @PostMapping("/{id}/update-status")
    public String updateApplicationStatus(@PathVariable Long id,
                                         @RequestParam ApplicationStatus status,
                                         @RequestParam(required = false) String employerNotes,
                                         RedirectAttributes redirectAttributes) {
        
        try {
            Application application = applicationService.getApplicationById(id);
            applicationService.updateApplicationStatus(id, status, employerNotes);
            
            redirectAttributes.addFlashAttribute("success", "Application status updated successfully!");
            return "redirect:/applications/job/" + application.getJob().getId();
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update application status: " + e.getMessage());
            return "redirect:/jobs/my-jobs";
        }
    }
    
    @PostMapping("/{id}/withdraw")
    public String withdrawApplication(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User applicant = userService.findByEmail(auth.getName());
            
            applicationService.withdrawApplication(id, applicant);
            
            redirectAttributes.addFlashAttribute("success", "Application withdrawn successfully!");
            return "redirect:/applications/my-applications";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to withdraw application: " + e.getMessage());
            return "redirect:/applications/my-applications";
        }
    }
}