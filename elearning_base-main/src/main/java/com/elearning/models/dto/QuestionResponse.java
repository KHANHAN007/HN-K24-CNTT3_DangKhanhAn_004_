package com.elearning.models.dto;

import com.elearning.models.entities.Question;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class QuestionResponse {
    private Long id;
    private String title;
    private String content;
    private Long courseId;
    private UserSummaryResponse author;
    private LocalDateTime createdAt;

    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getId(),
                question.getTitle(),
                question.getContent(),
                question.getCourse().getId(),
                UserSummaryResponse.from(question.getAuthor()),
                question.getCreatedAt());
    }
}
