package com.gigplatform.repository;

import com.gigplatform.entity.ApplicationStatus;
import com.gigplatform.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    boolean existsByJobIdAndWorkerId(Long jobId, Long workerId);

    Optional<JobApplication> findByJobIdAndWorkerId(Long jobId, Long workerId);

    @Query("""
            SELECT a FROM JobApplication a
            JOIN FETCH a.worker
            JOIN FETCH a.job
            WHERE a.worker.id = :workerId
            ORDER BY a.createdAt DESC
            """)
    List<JobApplication> findByWorkerIdWithDetails(@Param("workerId") Long workerId);

    @Query("""
            SELECT a FROM JobApplication a
            JOIN FETCH a.worker
            JOIN FETCH a.job
            WHERE a.job.id = :jobId
            ORDER BY a.createdAt DESC
            """)
    List<JobApplication> findByJobIdWithDetails(@Param("jobId") Long jobId);

    List<JobApplication> findByJobIdAndStatus(Long jobId, ApplicationStatus status);
}
