package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.AnswerResponse;
import com.elearning.models.dto.CreateAnswerRequest;
import com.elearning.models.dto.CreateQuestionRequest;
import com.elearning.models.dto.QuestionResponse;
import com.elearning.models.dto.VoteAnswerRequest;
import com.elearning.models.dto.VoteResultResponse;
import com.elearning.models.services.QnaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/qna")
@RequiredArgsConstructor
public class QnaController {
    private final QnaService qnaService;

    @PostMapping("/questions")
    public ResponseEntity<ApiResponse<QuestionResponse>> createQuestion(
            @RequestBody CreateQuestionRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                qnaService.createQuestion(request, authentication.getName()),
                "Question created successfully"));
    }

    @GetMapping("/courses/{courseId}/questions")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getQuestionsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(ApiResponse.success(
                qnaService.getQuestionsByCourse(courseId),
                "Fetched questions successfully"));
    }

    @PostMapping("/answers")
    public ResponseEntity<ApiResponse<AnswerResponse>> createAnswer(
            @RequestBody CreateAnswerRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                qnaService.createAnswer(request, authentication.getName()),
                "Answer created successfully"));
    }

    @GetMapping("/questions/{questionId}/answers")
    public ResponseEntity<ApiResponse<List<AnswerResponse>>> getAnswersByQuestion(@PathVariable Long questionId) {
        return ResponseEntity.ok(ApiResponse.success(
                qnaService.getAnswersByQuestion(questionId),
                "Fetched answers successfully"));
    }

    @PostMapping("/answers/{answerId}/votes")
    public ResponseEntity<ApiResponse<VoteResultResponse>> voteAnswer(
            @PathVariable Long answerId,
            @RequestBody VoteAnswerRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                qnaService.voteAnswer(answerId, request, authentication.getName()),
                "Vote submitted successfully"));
    }
}
