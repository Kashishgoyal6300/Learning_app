package com.Learningsite.learningsite.repository;

import com.Learningsite.learningsite.entity.LearningLogEntity;
import com.Learningsite.learningsite.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LearningLogRepository extends JpaRepository<LearningLogEntity, Long> {

    // Get logs of a user
    List<LearningLogEntity> findByUser(UserEntity user);

    // Get logs of a user for a specific date (for calendar)
    List<LearningLogEntity> findByUserAndDate(UserEntity user, LocalDate date);
}
