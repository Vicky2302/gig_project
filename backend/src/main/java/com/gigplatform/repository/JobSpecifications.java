package com.gigplatform.repository;

import com.gigplatform.entity.Job;
import com.gigplatform.entity.JobStatus;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class JobSpecifications {

    private JobSpecifications() {
    }

    public static Specification<Job> hasStatus(JobStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Job> categoryContains(String category) {
        return (root, query, cb) -> {
            if (category == null || category.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("category")), "%" + category.toLowerCase().trim() + "%");
        };
    }

    public static Specification<Job> locationContains(String location) {
        return (root, query, cb) -> {
            if (location == null || location.isBlank()) {
                return cb.conjunction();
            }
            return cb.like(cb.lower(root.get("location")), "%" + location.toLowerCase().trim() + "%");
        };
    }

    public static Specification<Job> maxBudget(BigDecimal budget) {
        return (root, query, cb) -> budget == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("budget"), budget);
    }

    public static Specification<Job> maxDuration(Integer durationHours) {
        return (root, query, cb) -> durationHours == null
                ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get("durationHours"), durationHours);
    }

    public static Specification<Job> ownedBy(Long workGiverId) {
        return (root, query, cb) -> workGiverId == null
                ? cb.conjunction()
                : cb.equal(root.get("workGiver").get("id"), workGiverId);
    }
}
