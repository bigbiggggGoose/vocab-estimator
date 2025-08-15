package com.example.vocabestimator.dto;

public class TextEstimateRequestDto {
    private Long userId;
    private String text;

    // 正确写法：getUserId，不是 getUserld（注意是字母 i，不是 L）
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
