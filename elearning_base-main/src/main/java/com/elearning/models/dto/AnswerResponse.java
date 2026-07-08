package com.elearning.models.dto;

import com.elearning.models.entities.Answer;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AnswerResponse {
    private Long id;
    private String content;
    private int upvoteCount;
    private int downvoteCount;
    private UserSummaryResponse author;
    private LocalDateTime createdAt;

    public static AnswerResponse from(Answer answer) {
        return new AnswerResponse(
                answer.getId(),
                answer.getContent(),
                answer.getUpvoteCount(),
                answer.getDownvoteCount(),
                UserSummaryResponse.from(answer.getAuthor()),
                answer.getCreatedAt());
    }
}
