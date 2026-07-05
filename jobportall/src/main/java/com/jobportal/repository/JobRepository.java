package com.jobportal.repository;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByActiveTrue();
    List<Job> findByEmployer(User employer);
    List<Job> findByCategoryAndActiveTrue(String category);
    List<Job> findByLocationContainingIgnoreCaseAndActiveTrue(String location);
    List<Job> findByJobTypeAndActiveTrue(String jobType);
    List<Job> findByTitleContainingIgnoreCaseAndActiveTrue(String title);
}