package com.elearning.models.dto;

import lombok.Data;

@Data
public class CreateQuestionRequest {
    private Long courseId;
    private String title;
    private String content;
}
