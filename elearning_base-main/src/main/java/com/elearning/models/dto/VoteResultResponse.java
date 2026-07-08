package com.elearning.models.dto;

import com.elearning.models.entities.VoteType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VoteResultResponse {
    private Long answerId;
    private VoteType voteType;
    private int upvoteCount;
    private int downvoteCount;
    private int authorReputation;
}
