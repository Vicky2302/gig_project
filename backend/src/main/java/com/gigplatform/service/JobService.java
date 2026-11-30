package com.gigplatform.service;

import com.gigplatform.dto.request.CreateJobRequest;
import com.gigplatform.dto.request.UpdateJobRequest;
import com.gigplatform.dto.response.JobResponse;
import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobStatus;
import com.gigplatform.entity.Role;
import com.gigplatform.entity.User;
import com.gigplatform.exception.ForbiddenException;
import com.gigplatform.exception.InvalidJobStateException;
import com.gigplatform.exception.ResourceNotFoundException;
import com.gigplatform.mapper.JobMapper;
import com.gigplatform.repository.JobRepository;
import com.gigplatform.repository.JobSpecifications;
import com.gigplatform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    @Transactional
    public JobResponse createJob(CreateJobRequest request) {
        User workGiver = SecurityUtils.getCurrentUser();
        ensureWorkGiver(workGiver);

        Job job = Job.builder()
                .workGiver(workGiver)
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .category(request.getCategory().trim())
                .location(request.getLocation().trim())
                .budget(request.getBudget())
                .durationHours(request.getDurationHours())
                .status(JobStatus.OPEN)
                .build();

        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> listOpenJobs(String category, String location, BigDecimal budget, Integer durationHours) {
        Specification<Job> spec = Specification
                .where(JobSpecifications.hasStatus(JobStatus.OPEN))
                .and(JobSpecifications.categoryContains(category))
                .and(JobSpecifications.locationContains(location))
                .and(JobSpecifications.maxBudget(budget))
                .and(JobSpecifications.maxDuration(durationHours));

        return jobRepository.findAll(spec).stream()
                .map(jobMapper::toJobResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getMyJobs(String scope) {
        User workGiver = SecurityUtils.getCurrentUser();
        ensureWorkGiver(workGiver);

        List<Job> jobs = switch (scope != null ? scope.toLowerCase() : "all") {
            case "active" -> jobRepository.findByWorkGiverIdAndStatusInOrderByCreatedAtDesc(
                    workGiver.getId(), List.of(JobStatus.WORKER_SELECTED, JobStatus.IN_PROGRESS));
            case "completed" -> jobRepository.findByWorkGiverIdAndStatusInOrderByCreatedAtDesc(
                    workGiver.getId(), List.of(JobStatus.COMPLETED));
            default -> jobRepository.findByWorkGiverIdOrderByCreatedAtDesc(workGiver.getId());
        };

        return jobs.stream().map(jobMapper::toJobResponse).toList();
    }

    @Transactional(readOnly = true)
    public JobResponse getJobById(Long id) {
        Job job = findJobOrThrow(id);
        return jobMapper.toJobResponse(job);
    }

    @Transactional
    public JobResponse updateJob(Long id, UpdateJobRequest request) {
        Job job = findOwnedJobOrThrow(id);
        ensureEditable(job);

        if (request.getTitle() != null) {
            job.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            job.setDescription(request.getDescription().trim());
        }
        if (request.getCategory() != null) {
            job.setCategory(request.getCategory().trim());
        }
        if (request.getLocation() != null) {
            job.setLocation(request.getLocation().trim());
        }
        if (request.getBudget() != null) {
            job.setBudget(request.getBudget());
        }
        if (request.getDurationHours() != null) {
            job.setDurationHours(request.getDurationHours());
        }

        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse cancelJob(Long id) {
        Job job = findOwnedJobOrThrow(id);
        ensureCancellable(job);
        job.setStatus(JobStatus.CANCELLED);
        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Long id) {
        Job job = findOwnedJobOrThrow(id);
        ensureDeletable(job);
        jobRepository.delete(job);
    }

    @Transactional
    public JobResponse startJob(Long id) {
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        Job job = jobRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.WORKER_SELECTED) {
            throw new InvalidJobStateException("Job must be in WORKER_SELECTED state to start work");
        }
        ensureSelectedWorker(job, worker);

        job.setStatus(JobStatus.IN_PROGRESS);
        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional
    public JobResponse completeJob(Long id) {
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        Job job = jobRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.IN_PROGRESS) {
            throw new InvalidJobStateException("Job must be in progress to complete work");
        }
        ensureSelectedWorker(job, worker);

        job.setStatus(JobStatus.COMPLETED);
        return jobMapper.toJobResponse(jobRepository.save(job));
    }

    @Transactional(readOnly = true)
    public List<JobResponse> getAssignedJobsForWorker(String scope) {
        User worker = SecurityUtils.getCurrentUser();
        ensureWorker(worker);

        List<Job> jobs = switch (scope != null ? scope.toLowerCase() : "all") {
            case "active" -> jobRepository.findBySelectedWorkerIdAndStatusInOrderByUpdatedAtDesc(
                    worker.getId(), List.of(JobStatus.WORKER_SELECTED, JobStatus.IN_PROGRESS));
            case "completed" -> jobRepository.findBySelectedWorkerIdAndStatusInOrderByUpdatedAtDesc(
                    worker.getId(), List.of(JobStatus.COMPLETED));
            default -> jobRepository.findBySelectedWorkerIdOrderByUpdatedAtDesc(worker.getId());
        };

        return jobs.stream().map(jobMapper::toJobResponse).toList();
    }

    private Job findJobOrThrow(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    private Job findOwnedJobOrThrow(Long id) {
        Job job = findJobOrThrow(id);
        User currentUser = SecurityUtils.getCurrentUser();
        if (!job.getWorkGiver().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to modify this job");
        }
        return job;
    }

    private void ensureWorkGiver(User user) {
        if (user.getRole() != Role.ROLE_WORK_GIVER) {
            throw new ForbiddenException("Only work givers can manage jobs");
        }
    }

    private void ensureEditable(Job job) {
        if (job.getStatus() != JobStatus.OPEN) {
            throw new InvalidJobStateException("Only open jobs can be edited");
        }
    }

    private void ensureCancellable(Job job) {
        if (job.getStatus() == JobStatus.COMPLETED) {
            throw new InvalidJobStateException("Completed jobs cannot be cancelled");
        }
        if (job.getStatus() == JobStatus.CANCELLED) {
            throw new InvalidJobStateException("Job is already cancelled");
        }
        if (job.getStatus() == JobStatus.IN_PROGRESS) {
            throw new InvalidJobStateException("Jobs in progress cannot be cancelled");
        }
    }

    private void ensureDeletable(Job job) {
        if (job.getStatus() != JobStatus.OPEN) {
            throw new InvalidJobStateException("Only open jobs can be deleted");
        }
    }

    private void ensureWorker(User user) {
        if (user.getRole() != Role.ROLE_WORKER) {
            throw new ForbiddenException("Only workers can perform this action");
        }
    }

    private void ensureSelectedWorker(Job job, User worker) {
        if (job.getSelectedWorker() == null || !job.getSelectedWorker().getId().equals(worker.getId())) {
            throw new ForbiddenException("Only the selected worker can perform this action on the job");
        }
    }
}
