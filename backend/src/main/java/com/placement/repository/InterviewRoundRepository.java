package com.placement.repository;

import com.placement.entity.InterviewRound;
import com.placement.entity.enums.RoundType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterviewRoundRepository extends JpaRepository<InterviewRound, Long> {
    List<InterviewRound> findByApplicationIdOrderByIdAsc(Long applicationId);
    Optional<InterviewRound> findByApplicationIdAndRoundType(Long applicationId, RoundType roundType);
    List<InterviewRound> findByApplicationStudentIdOrderByScheduledAtAsc(Long studentId);
}
