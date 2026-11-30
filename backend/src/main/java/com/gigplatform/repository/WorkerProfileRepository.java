package com.gigplatform.repository;

import com.gigplatform.entity.WorkerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;

public interface WorkerProfileRepository extends JpaRepository<WorkerProfile, Long> {

    @EntityGraph(attributePaths = "skills")
    Optional<WorkerProfile> findWithSkillsByUserId(Long userId);

    Optional<WorkerProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
