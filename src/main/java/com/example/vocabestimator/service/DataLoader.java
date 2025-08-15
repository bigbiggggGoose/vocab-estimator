package com.example.vocabestimator.service;

import com.example.vocabestimator.model.WordEntry;
import com.example.vocabestimator.repository.WordEntryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class DataLoader implements CommandLineRunner {
    private final WordEntryRepository wordRepo;

    public DataLoader(WordEntryRepository wordRepo) {
        this.wordRepo = wordRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        // 分别按词表来源判断是否已加载
        if (wordRepo.countBySourceList("NGSL") == 0) {
            loadNgsl();
        }
        if (wordRepo.countBySourceList("Oxford3000") == 0) {
            loadOxford();
        }
        if (wordRepo.countBySourceList("word_frequency2") == 0) {
            loadWordFrequency2();
        }
    }

    private void loadNgsl() throws Exception {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new ClassPathResource("data/NGSL_1.2.csv").getInputStream(), StandardCharsets.UTF_8))) {
            br.lines().skip(1).forEach(line -> {
                String[] cols = line.split(",");
                if (cols.length >= 2) {
                    String word = cols[0].trim().toLowerCase();
                    if (word.isEmpty()) return;
                    try {
                        int rank = Integer.parseInt(cols[1].trim());
                        WordEntry w = new WordEntry();
                        w.setWord(word);
                        w.setSourceList("NGSL");
                        w.setWordRank(rank);
                        wordRepo.save(w);
                    } catch (NumberFormatException ignore) {}
                }
            });
            System.out.println("Loaded NGSL words: " + wordRepo.countBySourceList("NGSL"));
        }
    }

    private void loadOxford() throws Exception {
        AtomicInteger counter = new AtomicInteger(1);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new ClassPathResource("data/Oxford3000.csv").getInputStream(), StandardCharsets.UTF_8))) {
            br.lines().skip(1).forEach(line -> {//skip(1)去掉第一行的表头
                String[] cols = line.split(",");
                if (cols.length >= 1) {
                    String word = cols[0].trim().toLowerCase();
                    // 如果已存在，则跳过
                    if (wordRepo.existsByWord(word)) {
                        return;
                    }
                    WordEntry w = new WordEntry();
                    w.setWord(word);
                    w.setSourceList("Oxford3000");
                    w.setWordRank(counter.getAndIncrement());
                    wordRepo.save(w);
                }
            });
            System.out.println("Loaded Oxford3000 words: " + wordRepo.countBySourceList("Oxford3000"));
        }
    }


    private void loadWordFrequency2() throws Exception {
        AtomicInteger counter = new AtomicInteger(1);
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                new ClassPathResource("data/word_frequency2.csv").getInputStream(), StandardCharsets.UTF_8))) {
            br.lines().skip(1).forEach(line -> {
                String[] cols = line.split(",");
                if (cols.length >= 1) {
                    String word = cols[0].trim().toLowerCase();
                    // 如果已存在，则跳过
                    if (wordRepo.existsByWord(word)) {
                        return;
                    }
                    WordEntry w = new WordEntry();
                    w.setWord(word);
                    w.setSourceList("word_frequency2");
                    w.setWordRank(counter.getAndIncrement());
                    wordRepo.save(w);
                }
            });
            System.out.println("Loaded word_frequency2 words: " + wordRepo.countBySourceList("word_frequency2"));
        }
    }
}
