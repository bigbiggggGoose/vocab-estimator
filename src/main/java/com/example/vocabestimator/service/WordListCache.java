package com.example.vocabestimator.service;

import com.example.vocabestimator.repository.WordEntryRepository;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class WordListCache {
    // 与 EstimateService 的分段保持一致
    public static final int HIGH_MAX_RANK = 7000;
    public static final int MID_MAX_RANK  = 17000;
    public static final int TOTAL_VOCAB   = 52941;

    private final WordEntryRepository wordRepo;

    private Set<String> highSet = new HashSet<>();
    private Set<String> midSet  = new HashSet<>();
    private Set<String> lowSet  = new HashSet<>();

    public WordListCache(WordEntryRepository wordRepo) {
        this.wordRepo = wordRepo;
    }

    @EventListener(ApplicationReadyEvent.class)
    public synchronized void reload() {
        List<String> highWords = wordRepo.findWordsByRankRange(1, HIGH_MAX_RANK);
        List<String> midWords  = wordRepo.findWordsByRankRange(HIGH_MAX_RANK + 1, MID_MAX_RANK);
        List<String> lowWords  = wordRepo.findWordsByRankRange(MID_MAX_RANK + 1, TOTAL_VOCAB);

        this.highSet = toLowerSet(highWords);
        this.midSet  = toLowerSet(midWords);
        this.lowSet  = toLowerSet(lowWords);
    }

    private Set<String> toLowerSet(List<String> words) {
        Set<String> set = new HashSet<>((int) (words.size() / 0.75) + 1);
        for (String w : words) {
            if (w != null) {
                set.add(w.toLowerCase(Locale.ROOT));
            }
        }
        return set;
    }

    public Set<String> getHighSet() { return highSet; }
    public Set<String> getMidSet()  { return midSet; }
    public Set<String> getLowSet()  { return lowSet; }
}


