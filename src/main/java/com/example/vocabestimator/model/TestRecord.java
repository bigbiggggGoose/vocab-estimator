package com.example.vocabestimator.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_record")
public class TestRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String testType; // TEXT 或 QUIZ

    private int estimate;

    private int ciLow;

    private int ciHigh;

    private String level;

    private LocalDateTime timestamp;

    public TestRecord() {}

    // Getter and Setter 方法 ↓↓↓↓↓

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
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

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
