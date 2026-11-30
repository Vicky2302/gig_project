package com.gigplatform.repository;

import com.gigplatform.entity.WorkGiverProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkGiverProfileRepository extends JpaRepository<WorkGiverProfile, Long> {

    Optional<WorkGiverProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
