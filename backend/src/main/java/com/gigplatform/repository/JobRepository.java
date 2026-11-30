package com.gigplatform.repository;

import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    List<Job> findByWorkGiverIdOrderByCreatedAtDesc(Long workGiverId);

    List<Job> findBySelectedWorkerIdOrderByUpdatedAtDesc(Long workerId);

    List<Job> findBySelectedWorkerIdAndStatusInOrderByUpdatedAtDesc(Long workerId, List<JobStatus> statuses);

    List<Job> findByWorkGiverIdAndStatusInOrderByCreatedAtDesc(Long workGiverId, List<JobStatus> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT j FROM Job j WHERE j.id = :id")
    Optional<Job> findByIdForUpdate(@Param("id") Long id);
}
