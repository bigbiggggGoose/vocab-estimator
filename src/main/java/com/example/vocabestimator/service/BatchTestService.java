package com.example.vocabestimator.service;

import com.example.vocabestimator.dto.BatchResultDto;
import com.example.vocabestimator.dto.WordAnswerDto;
import com.example.vocabestimator.repository.WordEntryRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BatchTestService {
    private final EstimateService estimateService;
    private final WordEntryRepository wordRepo;

    public BatchTestService(EstimateService estimateService,
                            WordEntryRepository wordRepo) {
        this.estimateService = estimateService;
        this.wordRepo = wordRepo;
    }

    public List<BatchResultDto> computeStability(List<Integer> proportions,
                                                 List<Integer> lengths,
                                                 int runs) {
        List<String> vocabulary = wordRepo.findAllWords();
        List<BatchResultDto> results = new ArrayList<>();

        Random rand = new Random();
        for (int p : proportions) {
            for (int L : lengths) {
                List<Integer> estimates = new ArrayList<>();
                for (int i = 0; i < runs; i++) {
                    Collections.shuffle(vocabulary, rand);
                    List<WordAnswerDto> sample = vocabulary.stream()
                            .limit(L)
                            .map(word -> {
                                WordAnswerDto dto = new WordAnswerDto();
                                dto.setWord(word);
                                dto.setKnown(rand.nextInt(100) < p);
                                return dto;
                            }).collect(Collectors.toList());
                    estimates.add(estimateService.estimateFromQuiz(0L, sample).getEstimate());
                }
                double avg = estimates.stream().mapToInt(x->x).average().orElse(0);
                double var = estimates.stream()
                        .mapToDouble(x->(x-avg)*(x-avg))
                        .average().orElse(0);
                BatchResultDto dto = new BatchResultDto();
                dto.setProportion(p);
                dto.setLength(L);
                dto.setAverage(avg);
                dto.setVariance(var);
                results.add(dto);
            }
        }
        return results;
    }

    /**
     * 将 computeStability 的结果写出到 CSV
     * @param proportions 已知词比例列表
     * @param lengths 测试长度列表
     * @param runs 重复次数
     * @param outputFile CSV 输出路径
     */
    public void exportStabilityToCsv(List<Integer> proportions,
                                     List<Integer> lengths,
                                     int runs,
                                     Path outputFile) throws IOException {
        List<BatchResultDto> results = computeStability(proportions, lengths, runs);
        // 确保父目录存在
        Files.createDirectories(outputFile.getParent());
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(outputFile))) {
            // 写入表头
            pw.println("proportion,length,average,variance");
            // 写入每行数据
            for (BatchResultDto dto : results) {
                pw.printf("%d,%d,%.2f,%.2f%n",
                        dto.getProportion(),
                        dto.getLength(),
                        dto.getAverage(),
                        dto.getVariance());
            }
        }
    }
}
