package com.example.vocabestimator.dto;

public class WordAnswerDto {
    private String word;
    private boolean known;

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public boolean isKnown() {
        return known;
    }

    public void setKnown(boolean known) {
        this.known = known;
    }
}
