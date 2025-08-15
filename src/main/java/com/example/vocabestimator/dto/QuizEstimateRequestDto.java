package com.example.vocabestimator.dto;

import java.util.List;

public class QuizEstimateRequestDto {
    private Long userId;
    private List<WordAnswerDto> answers;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<WordAnswerDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<WordAnswerDto> answers) {
        this.answers = answers;
    }
}
