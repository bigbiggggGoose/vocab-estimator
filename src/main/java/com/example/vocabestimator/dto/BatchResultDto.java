package com.example.vocabestimator.dto;

/**
 * 批量测试结果 DTO
 */
public class BatchResultDto {
    private int proportion;
    private int length;
    private double average;
    private double variance;

    public BatchResultDto() {}

    public int getProportion() {
        return proportion;
    }
    public void setProportion(int proportion) {
        this.proportion = proportion;
    }
    public int getLength() {
        return length;
    }
    public void setLength(int length) {
        this.length = length;
    }
    public double getAverage() {
        return average;
    }
    public void setAverage(double average) {
        this.average = average;
    }
    public double getVariance() {
        return variance;
    }
    public void setVariance(double variance) {
        this.variance = variance;
    }
}
