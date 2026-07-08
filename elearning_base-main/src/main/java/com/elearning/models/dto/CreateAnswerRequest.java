package com.elearning.models.dto;

import lombok.Data;

@Data
public class CreateAnswerRequest {
    private Long questionId;
    private String content;
}
