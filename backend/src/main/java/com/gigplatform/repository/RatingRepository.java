package com.gigplatform.repository;

import com.gigplatform.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    boolean existsByJobIdAndFromUserId(Long jobId, Long fromUserId);

    Optional<Rating> findByJobIdAndFromUserId(Long jobId, Long fromUserId);

    @Query("""
            SELECT r FROM Rating r
            JOIN FETCH r.job
            JOIN FETCH r.fromUser
            WHERE r.toUser.id = :userId
            ORDER BY r.createdAt DESC
            """)
    List<Rating> findByToUserIdWithDetails(@Param("userId") Long userId);

    @Query("""
            SELECT r FROM Rating r
            JOIN FETCH r.fromUser
            JOIN FETCH r.toUser
            WHERE r.job.id = :jobId
            ORDER BY r.createdAt DESC
            """)
    List<Rating> findByJobIdWithDetails(@Param("jobId") Long jobId);

    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.toUser.id = :userId")
    Double findAverageRatingByToUserId(@Param("userId") Long userId);
}
