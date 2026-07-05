package com.jobportal.service;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService {
    
    @Autowired
    private JobRepository jobRepository;
    
    public List<Job> getAllActiveJobs() {
        return jobRepository.findByActiveTrue();
    }
    
    public List<Job> getJobsByEmployer(User employer) {
        return jobRepository.findByEmployer(employer);
    }
    
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found with id: " + id));
    }
    
    public List<Job> searchJobs(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllActiveJobs();
        }
        return jobRepository.findByTitleContainingIgnoreCaseAndActiveTrue(keyword);
    }
    
    public List<Job> filterJobs(String location, String jobType, String category) {
        List<Job> jobs = getAllActiveJobs();
        
        if (location != null && !location.trim().isEmpty()) {
            jobs = jobRepository.findByLocationContainingIgnoreCaseAndActiveTrue(location);
        }
        
        if (jobType != null && !jobType.trim().isEmpty()) {
            jobs.retainAll(jobRepository.findByJobTypeAndActiveTrue(jobType));
        }
        
        if (category != null && !category.trim().isEmpty()) {
            jobs.retainAll(jobRepository.findByCategoryAndActiveTrue(category));
        }
        
        return jobs;
    }
    
    public Job createJob(String title, String location, String jobType, String description, 
                        String requirements, String salaryRange, String experienceLevel, 
                        String category, LocalDate applicationDeadline, User employer) {
        Job job = new Job();
        job.setTitle(title);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setSalaryRange(salaryRange);
        job.setExperienceLevel(experienceLevel);
        job.setCategory(category);
        job.setApplicationDeadline(applicationDeadline);
        job.setEmployer(employer);
        job.setActive(true);
        job.setPostedDate(LocalDateTime.now());
        
        return jobRepository.save(job);
    }
    
    public Job updateJob(Long id, String title, String location, String jobType, String description,
                        String requirements, String salaryRange, String experienceLevel,
                        String category, LocalDate applicationDeadline, boolean active) {
        Job job = getJobById(id);
        job.setTitle(title);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setSalaryRange(salaryRange);
        job.setExperienceLevel(experienceLevel);
        job.setCategory(category);
        job.setApplicationDeadline(applicationDeadline);
        job.setActive(active);
        
        return jobRepository.save(job);
    }
    
    public void deleteJob(Long id) {
        Job job = getJobById(id);
        job.setActive(false);
        jobRepository.save(job);
    }
    
    public void incrementJobViews(Long id) {
        Job job = getJobById(id);
        job.incrementViews();
        jobRepository.save(job);
    }
    
    public List<String> getAllCategories() {
        return List.of("Information Technology", "Finance", "Healthcare", "Education", 
                      "Marketing", "Sales", "Engineering", "Design", "Human Resources", 
                      "Operations", "Customer Service", "Other");
    }
    
    public List<String> getAllJobTypes() {
        return List.of("FULL_TIME", "PART_TIME", "CONTRACT", "INTERNSHIP", "FREELANCE");
    }
    
    public List<String> getAllExperienceLevels() {
        return List.of("ENTRY", "MID", "SENIOR", "EXECUTIVE");
    }
}