package com.jobportal.service;

import com.jobportal.model.Application;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.ApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {
    
    @Autowired
    private ApplicationRepository applicationRepository;
    
    public List<Application> getApplicationsByApplicant(User applicant) {
        return applicationRepository.findByApplicant(applicant);
    }
    
    public List<Application> getApplicationsByJob(Job job) {
        return applicationRepository.findByJob(job);
    }
    
    public List<Application> getApplicationsByJobAndStatus(Job job, ApplicationStatus status) {
        return applicationRepository.findByJobAndStatus(job, status);
    }
    
    public List<Application> getApplicationsByApplicantAndStatus(User applicant, ApplicationStatus status) {
        return applicationRepository.findByApplicantAndStatus(applicant, status);
    }
    
    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found with id: " + id));
    }
    
    public boolean hasUserAppliedForJob(Job job, User applicant) {
        return applicationRepository.existsByJobAndApplicant(job, applicant);
    }
    
    public long getApplicationCountForJob(Job job) {
        return applicationRepository.countByJob(job);
    }
    
    @Transactional
    public Application applyForJob(String coverLetter, String resume, Job job, User applicant) {
        if (hasUserAppliedForJob(job, applicant)) {
            throw new RuntimeException("You have already applied for this job");
        }
        
        Application application = new Application();
        application.setCoverLetter(coverLetter);
        application.setResume(resume);
        application.setJob(job);
        application.setApplicant(applicant);
        application.setStatus(ApplicationStatus.PENDING);
        application.setAppliedDate(LocalDateTime.now());
        
        return applicationRepository.save(application);
    }
    
    @Transactional
    public Application updateApplicationStatus(Long id, ApplicationStatus status, String employerNotes) {
        Application application = getApplicationById(id);
        application.setStatus(status);
        application.setEmployerNotes(employerNotes);
        application.setReviewedDate(LocalDateTime.now());
        
        return applicationRepository.save(application);
    }
    
    @Transactional
    public void withdrawApplication(Long id, User applicant) {
        Application application = getApplicationById(id);
        
        if (!application.getApplicant().getId().equals(applicant.getId())) {
            throw new RuntimeException("You are not authorized to withdraw this application");
        }
        
        applicationRepository.delete(application);
    }
}