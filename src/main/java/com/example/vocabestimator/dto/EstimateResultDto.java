package com.example.vocabestimator.dto;

/**
 * DTO for returning estimated vocabulary results
 */
public class EstimateResultDto {
    private int estimate;
    private int ciLow;
    private int ciHigh;
    private String level;

    public EstimateResultDto() {}

    // Constructor for convenience
    public EstimateResultDto(int estimate, int ciLow, int ciHigh, String level) {
        this.estimate = estimate;
        this.ciLow = ciLow;
        this.ciHigh = ciHigh;
        this.level = level;
    }

    public int getEstimate() {
        return estimate;
    }

    public void setEstimate(int estimate) {
        this.estimate = estimate;
    }

    public int getCiLow() {
        return ciLow;
    }

    public void setCiLow(int ciLow) {
        this.ciLow = ciLow;
    }

    public int getCiHigh() {
        return ciHigh;
    }

    public void setCiHigh(int ciHigh) {
        this.ciHigh = ciHigh;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }
}