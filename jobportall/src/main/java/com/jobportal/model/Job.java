package com.jobportal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "jobs")
public class Job {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String title;
    
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false)
    private String location;
    
    @NotBlank
    @Size(max = 50)
    @Column(nullable = false)
    private String jobType; // FULL_TIME, PART_TIME, CONTRACT, INTERNSHIP
    
    @NotBlank
    @Column(nullable = false, length = 2000)
    private String description;
    
    @NotBlank
    @Column(nullable = false, length = 1000)
    private String requirements;
    
    @Column
    private String salaryRange;
    
    @Column
    private String experienceLevel; // ENTRY, MID, SENIOR, EXECUTIVE
    
    @Column
    private String category; // IT, FINANCE, MARKETING, etc.
    
    @Column(nullable = false)
    private boolean active = true;
    
    @Column(nullable = false)
    private LocalDateTime postedDate = LocalDateTime.now();
    
    @Column
    private LocalDate applicationDeadline;
    
    @Column
    private Integer views = 0;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;
    
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Application> applications = new java.util.HashSet<>();
    
    public Job() {
    }
    
    public Job(String title, String location, String jobType, String description, 
               String requirements, User employer) {
        this.title = title;
        this.location = location;
        this.jobType = jobType;
        this.description = description;
        this.requirements = requirements;
        this.employer = employer;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getJobType() {
        return jobType;
    }
    
    public void setJobType(String jobType) {
        this.jobType = jobType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getRequirements() {
        return requirements;
    }
    
    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }
    
    public String getSalaryRange() {
        return salaryRange;
    }
    
    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }
    
    public String getExperienceLevel() {
        return experienceLevel;
    }
    
    public void setExperienceLevel(String experienceLevel) {
        this.experienceLevel = experienceLevel;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public LocalDateTime getPostedDate() {
        return postedDate;
    }
    
    public void setPostedDate(LocalDateTime postedDate) {
        this.postedDate = postedDate;
    }
    
    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }
    
    public void setApplicationDeadline(LocalDate applicationDeadline) {
        this.applicationDeadline = applicationDeadline;
    }
    
    public Integer getViews() {
        return views;
    }
    
    public void setViews(Integer views) {
        this.views = views;
    }
    
    public User getEmployer() {
        return employer;
    }
    
    public void setEmployer(User employer) {
        this.employer = employer;
    }
    
    public Set<Application> getApplications() {
        return applications;
    }
    
    public void setApplications(Set<Application> applications) {
        this.applications = applications;
    }
    
    public void incrementViews() {
        this.views++;
    }
}