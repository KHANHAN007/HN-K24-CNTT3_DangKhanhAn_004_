package com.elearning.models.repositories;

import com.elearning.models.entities.AnswerVote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnswerVoteRepository extends JpaRepository<AnswerVote, Long> {
    Optional<AnswerVote> findByAnswerIdAndVoterId(Long answerId, Long voterId);
}
