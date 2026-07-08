package com.elearning.models.repositories;

import com.elearning.models.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
