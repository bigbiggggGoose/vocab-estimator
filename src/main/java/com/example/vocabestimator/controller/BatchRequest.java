package com.example.vocabestimator.controller;

import java.util.List;

/**
 * 接收前端批量测试请求参数
 */
public class BatchRequest {
    private List<Integer> proportions;
    private List<Integer> lengths;
    private int runs;

    public BatchRequest() {}

    public List<Integer> getProportions() {
        return proportions;
    }
    public void setProportions(List<Integer> proportions) {
        this.proportions = proportions;
    }
    public List<Integer> getLengths() {
        return lengths;
    }
    public void setLengths(List<Integer> lengths) {
        this.lengths = lengths;
    }
    public int getRuns() {
        return runs;
    }
    public void setRuns(int runs) {
        this.runs = runs;
    }
}
