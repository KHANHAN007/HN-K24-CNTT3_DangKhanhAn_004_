package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.AnswerResponse;
import com.elearning.models.dto.CreateAnswerRequest;
import com.elearning.models.dto.CreateQuestionRequest;
import com.elearning.models.dto.QuestionResponse;
import com.elearning.models.dto.VoteAnswerRequest;
import com.elearning.models.dto.VoteResultResponse;
import com.elearning.models.entities.Answer;
import com.elearning.models.entities.AnswerVote;
import com.elearning.models.entities.Course;
import com.elearning.models.entities.Question;
import com.elearning.models.entities.User;
import com.elearning.models.entities.VoteType;
import com.elearning.models.repositories.AnswerRepository;
import com.elearning.models.repositories.AnswerVoteRepository;
import com.elearning.models.repositories.CourseRepository;
import com.elearning.models.repositories.QuestionRepository;
import com.elearning.models.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QnaService {
    private static final int UPVOTE_REPUTATION = 5;
    private static final int DOWNVOTE_REPUTATION = -2;

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final AnswerVoteRepository answerVoteRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Transactional
    public QuestionResponse createQuestion(CreateQuestionRequest request, String currentEmail) {
        validateText(request.getTitle(), "Question title is required");
        validateText(request.getContent(), "Question content is required");

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException(404, "Course not found"));
        User author = getUserByEmail(currentEmail);

        Question question = new Question();
        question.setTitle(request.getTitle().trim());
        question.setContent(request.getContent().trim());
        question.setCourse(course);
        question.setAuthor(author);
        question.setCreatedAt(LocalDateTime.now());

        return QuestionResponse.from(questionRepository.save(question));
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new BusinessException(404, "Course not found");
        }
        return questionRepository.findByCourseIdOrderByCreatedAtDesc(courseId)
                .stream()
                .map(QuestionResponse::from)
                .toList();
    }

    @Transactional
    public AnswerResponse createAnswer(CreateAnswerRequest request, String currentEmail) {
        validateText(request.getContent(), "Answer content is required");

        User author = getUserByEmail(currentEmail);
        if (author.getReputation() < 0) {
            throw new BusinessException(403,
                    "User reputation is below 0, so this user is not allowed to post answers");
        }

        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new BusinessException(404, "Question not found"));

        Answer answer = new Answer();
        answer.setContent(request.getContent().trim());
        answer.setQuestion(question);
        answer.setAuthor(author);
        answer.setCreatedAt(LocalDateTime.now());

        return AnswerResponse.from(answerRepository.save(answer));
    }

    @Transactional(readOnly = true)
    public List<AnswerResponse> getAnswersByQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new BusinessException(404, "Question not found");
        }
        return answerRepository.findByQuestionIdOrderByCreatedAtAsc(questionId)
                .stream()
                .map(AnswerResponse::from)
                .toList();
    }

    @Transactional
    public VoteResultResponse voteAnswer(Long answerId, VoteAnswerRequest request, String currentEmail) {
        if (request.getVoteType() == null) {
            throw new BusinessException(400, "Vote type is required");
        }

        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new BusinessException(404, "Answer not found"));
        User voter = getUserByEmail(currentEmail);

        if (answer.getAuthor().getId().equals(voter.getId())) {
            throw new BusinessException(400, "User cannot vote for their own answer");
        }

        AnswerVote vote = answerVoteRepository.findByAnswerIdAndVoterId(answerId, voter.getId())
                .orElse(null);
        if (vote != null && vote.getVoteType() == request.getVoteType()) {
            return buildVoteResult(answer, vote.getVoteType());
        }

        if (vote != null) {
            revertVote(answer, vote.getVoteType());
        } else {
            vote = new AnswerVote();
            vote.setAnswer(answer);
            vote.setVoter(voter);
        }

        applyVote(answer, request.getVoteType());
        vote.setVoteType(request.getVoteType());
        vote.setVotedAt(LocalDateTime.now());

        answerVoteRepository.save(vote);
        answerRepository.save(answer);
        userRepository.save(answer.getAuthor());

        return buildVoteResult(answer, vote.getVoteType());
    }

    private void applyVote(Answer answer, VoteType voteType) {
        if (voteType == VoteType.UPVOTE) {
            answer.setUpvoteCount(answer.getUpvoteCount() + 1);
            answer.getAuthor().setReputation(answer.getAuthor().getReputation() + UPVOTE_REPUTATION);
            return;
        }

        answer.setDownvoteCount(answer.getDownvoteCount() + 1);
        answer.getAuthor().setReputation(answer.getAuthor().getReputation() + DOWNVOTE_REPUTATION);
    }

    private void revertVote(Answer answer, VoteType voteType) {
        if (voteType == VoteType.UPVOTE) {
            answer.setUpvoteCount(Math.max(0, answer.getUpvoteCount() - 1));
            answer.getAuthor().setReputation(answer.getAuthor().getReputation() - UPVOTE_REPUTATION);
            return;
        }

        answer.setDownvoteCount(Math.max(0, answer.getDownvoteCount() - 1));
        answer.getAuthor().setReputation(answer.getAuthor().getReputation() - DOWNVOTE_REPUTATION);
    }

    private VoteResultResponse buildVoteResult(Answer answer, VoteType voteType) {
        return new VoteResultResponse(
                answer.getId(),
                voteType,
                answer.getUpvoteCount(),
                answer.getDownvoteCount(),
                answer.getAuthor().getReputation());
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(404, "Current user not found"));
    }

    private void validateText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new BusinessException(400, message);
        }
    }
}
