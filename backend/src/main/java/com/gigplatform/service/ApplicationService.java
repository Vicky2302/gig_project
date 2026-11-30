package com.gigplatform.service;

import com.gigplatform.dto.request.ApplyJobRequest;
import com.gigplatform.dto.response.ApplicationResponse;
import com.gigplatform.entity.ApplicationStatus;
import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobApplication;
import com.gigplatform.entity.JobStatus;
import com.gigplatform.entity.Role;
import com.gigplatform.entity.User;
import com.gigplatform.exception.DuplicateApplicationException;
import com.gigplatform.exception.ForbiddenException;
import com.gigplatform.exception.InvalidJobStateException;
import com.gigplatform.exception.ResourceNotFoundException;
import com.gigplatform.mapper.ApplicationMapper;
import com.gigplatform.repository.JobApplicationRepository;
import com.gigplatform.repository.JobRepository;
import com.gigplatform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public ApplicationResponse apply(Long jobId, ApplyJobRequest request) {
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN) {
            throw new InvalidJobStateException("Applications are only allowed for open jobs");
        }

        if (applicationRepository.existsByJobIdAndWorkerId(jobId, worker.getId())) {
            throw new DuplicateApplicationException("Worker has already applied for this job");
        }

        JobApplication application = JobApplication.builder()
                .job(job)
                .worker(worker)
                .proposedPrice(request.getProposedPrice())
                .message(request.getMessage() != null ? request.getMessage().trim() : null)
                .status(ApplicationStatus.PENDING)
                .build();

        try {
            JobApplication saved = applicationRepository.save(application);
            return applicationMapper.toApplicationResponse(saved);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateApplicationException("Worker has already applied for this job");
        }
    }

    @Transactional
    public void withdraw(Long applicationId) {
        JobApplication application = findApplicationOrThrow(applicationId);
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        if (!application.getWorker().getId().equals(worker.getId())) {
            throw new ForbiddenException("You can only withdraw your own applications");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidJobStateException("Only pending applications can be withdrawn");
        }

        application.setStatus(ApplicationStatus.WITHDRAWN);
        applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications() {
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        return applicationRepository.findByWorkerIdWithDetails(worker.getId()).stream()
                .map(applicationMapper::toApplicationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getJobApplications(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        ensureWorkGiverOwnsJob(job);

        return applicationRepository.findByJobIdWithDetails(jobId).stream()
                .map(applicationMapper::toApplicationResponse)
                .toList();
    }

    @Transactional
    public ApplicationResponse acceptApplication(Long applicationId) {
        JobApplication application = findApplicationOrThrow(applicationId);
        Job job = jobRepository.findByIdForUpdate(application.getJob().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        ensureWorkGiverOwnsJob(job);

        if (job.getStatus() != JobStatus.OPEN) {
            throw new InvalidJobStateException("A worker has already been selected for this job");
        }

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidJobStateException("Only pending applications can be accepted");
        }

        application.setStatus(ApplicationStatus.ACCEPTED);
        job.setStatus(JobStatus.WORKER_SELECTED);
        job.setSelectedWorker(application.getWorker());

        List<JobApplication> pendingApplications =
                applicationRepository.findByJobIdAndStatus(job.getId(), ApplicationStatus.PENDING);
        for (JobApplication pending : pendingApplications) {
            if (pending.getId().equals(application.getId())) {
                pending.setStatus(ApplicationStatus.ACCEPTED);
            } else {
                pending.setStatus(ApplicationStatus.REJECTED);
            }
        }

        applicationRepository.saveAll(pendingApplications);
        applicationRepository.save(application);
        jobRepository.save(job);

        return applicationMapper.toApplicationResponse(application);
    }

    @Transactional
    public ApplicationResponse rejectApplication(Long applicationId) {
        JobApplication application = findApplicationOrThrow(applicationId);
        ensureWorkGiverOwnsJob(application.getJob());

        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new InvalidJobStateException("Only pending applications can be rejected");
        }

        application.setStatus(ApplicationStatus.REJECTED);
        JobApplication saved = applicationRepository.save(application);
        return applicationMapper.toApplicationResponse(saved);
    }

    private JobApplication findApplicationOrThrow(Long applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    private void ensureWorker(User user) {
        if (user.getRole() != Role.ROLE_WORKER) {
            throw new ForbiddenException("Only workers can apply for jobs");
        }
    }

    private void ensureWorkGiverOwnsJob(Job job) {
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser.getRole() != Role.ROLE_WORK_GIVER
                || !job.getWorkGiver().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to manage applications for this job");
        }
    }
}
