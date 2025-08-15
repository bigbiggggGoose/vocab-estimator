package com.example.vocabestimator.controller;

import com.example.vocabestimator.dto.EstimateResultDto;
import com.example.vocabestimator.dto.QuizEstimateRequestDto;
import com.example.vocabestimator.dto.TextEstimateRequestDto;
import com.example.vocabestimator.service.EstimateService;
import com.example.vocabestimator.repository.TestRecordRepository;
import com.example.vocabestimator.model.TestRecord;
import com.example.vocabestimator.repository.WordEntryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/estimate")
public class EstimateController {
    private final EstimateService estimateService;
    private final WordEntryRepository wordRepo;
    private final TestRecordRepository testRecordRepository;

    public EstimateController(EstimateService estimateService,
                              WordEntryRepository wordRepo,
                              TestRecordRepository testRecordRepository) {
        this.estimateService = estimateService;
        this.wordRepo = wordRepo;
        this.testRecordRepository = testRecordRepository;
    }

    @PostMapping("/text")
    public ResponseEntity<EstimateResultDto> estimateByText(@RequestBody TextEstimateRequestDto req) {
        EstimateResultDto result = estimateService.estimateFromText(req.getUserId(), req.getText());
        saveRecord(req.getUserId(), "TEXT", result);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/quiz")
    public ResponseEntity<EstimateResultDto> estimateByQuiz(@RequestBody QuizEstimateRequestDto req) {
        EstimateResultDto result = estimateService.estimateFromQuiz(req.getUserId(), req.getAnswers());
        saveRecord(req.getUserId(), "QUIZ", result);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/quiz/words")
    public ResponseEntity<Map<String, List<String>>> getQuizWords(
            @RequestParam(defaultValue = "50") int count,
            @RequestParam(defaultValue = "1") int startRank,
            @RequestParam(defaultValue = "52941") int endRank) {
        if (startRank < 1) startRank = 1;
        if (endRank < startRank) endRank = startRank;
        List<String> all = wordRepo.findWordsByRankRange(startRank, endRank);
        Collections.shuffle(all);
        List<String> sample = all.stream().limit(Math.max(1, count)).collect(Collectors.toList());
        return ResponseEntity.ok(Collections.singletonMap("words", sample));
    }

    private void saveRecord(Long userId, String type, EstimateResultDto r) {
        try {
            if (userId == null) return;
            TestRecord tr = new TestRecord();
            tr.setUserId(userId);
            tr.setTestType(type);
            tr.setEstimate(r.getEstimate());
            tr.setCiLow(r.getCiLow());
            tr.setCiHigh(r.getCiHigh());
            tr.setLevel(r.getLevel());
            tr.setTimestamp(java.time.LocalDateTime.now());
            testRecordRepository.save(tr);
        } catch (Exception ignore) {}
    }

    @GetMapping("/records")
    public ResponseEntity<List<TestRecord>> listRecords(@RequestParam Long userId) {
        return ResponseEntity.ok(testRecordRepository.findByUserIdOrderByTimestampDesc(userId));
    }
}
