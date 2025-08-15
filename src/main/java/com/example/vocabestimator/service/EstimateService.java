package com.example.vocabestimator.service;

import com.example.vocabestimator.dto.EstimateResultDto;
import com.example.vocabestimator.dto.WordAnswerDto;
import com.example.vocabestimator.model.WordEntry;
import com.example.vocabestimator.repository.WordEntryRepository;
import org.springframework.stereotype.Service;
import com.example.vocabestimator.util.LemmatizerUtil;

import java.util.Locale;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class EstimateService {
    private final WordEntryRepository wordRepo;
    private final WordListCache wordListCache;

    private static final int TOTAL_VOCAB    = 52941; // 词表总量

    // 频段权重(可微调)
    private static final double W_HIGH = 0.25;
    private static final double W_MID  = 0.4;
    private static final double W_LOW  = 0.35;

    public EstimateService(WordEntryRepository wordRepo, WordListCache wordListCache) {
        this.wordRepo = wordRepo;
        this.wordListCache = wordListCache;
    }

    /**
     * 基于文章文本使用频段覆盖率加权估算词汇量
     */
    public EstimateResultDto estimateFromText(Long userId, String text) {
        //  分词并去重
        Set<String> tokens = Arrays.stream(text.toLowerCase().split("[^a-zA-Z]+"))
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .map(LemmatizerUtil::lemmatize)
                .flatMap(w -> {
                if (w.endsWith("s") && w.length() > 1) {
                    String singular = w.substring(0, w.length() - 1);
                    return Stream.of(w, singular);
                } else {
                    return Stream.of(w);
                }
            })
                .collect(Collectors.toSet());
        int n = tokens.size();
        if (n == 0) {
            return new EstimateResultDto(0, 0, 0, "初级");
        }

        // 2. 统计各频段已知词数量（使用缓存，避免每次查库与构建集合）
        java.util.Set<String> highSet = wordListCache.getHighSet();
        java.util.Set<String> midSet  = wordListCache.getMidSet();
        java.util.Set<String> lowSet  = wordListCache.getLowSet();
       // List<String> highWords = wordRepo.findWordsByRankRange(1, HIGH_MAX_RANK);

       // List<String> midWords  = wordRepo.findWordsByRankRange(HIGH_MAX_RANK+1, MID_MAX_RANK);

       // List<String> lowWords  = wordRepo.findWordsByRankRange(MID_MAX_RANK+1, TOTAL_VOCAB);

        int kh = overlap(tokens, highSet);
        int km = overlap(tokens, midSet);
        int kl = overlap(tokens, lowSet);

        // 3. 计算频段覆盖率
        double ph = highSet == null || highSet.isEmpty() ? 0 : (double) kh / highSet.size();
        double pm = midSet  == null || midSet.isEmpty()  ? 0 : (double) km / midSet.size();
        double pl = lowSet  == null || lowSet.isEmpty()  ? 0 : (double) kl / lowSet.size();

        // 4. 加权得分
        double score = W_HIGH * ph + W_MID * pm + W_LOW * pl;
        int estimate = (int) Math.round(score * TOTAL_VOCAB);

        // 5. 置信区间  1.96-->95%落在该区间
        double margin = 1.96 * Math.sqrt(score * (1 - score) / n);
        int ciLow  = (int) (Math.max(0, score - margin) * TOTAL_VOCAB);
        int ciHigh = (int) (Math.min(1, score + margin) * TOTAL_VOCAB);

        // 6. 水平分类阈值
        String level;
        if (score < 0.3)          level = "初级";
        else if (score < 0.5)     level = "中级";
        else if (score < 0.75)    level = "高级";
        else                      level = "近母语";

        return new EstimateResultDto(estimate, ciLow, ciHigh, level);
    }

    /**
     * 基于单词测验的稳健估算：
     * - 使用词频排名加权（高频答对“信息量”小，低频答对“信息量”大）
     * - 采用自举法（bootstrap）计算置信区间
     */
    public EstimateResultDto estimateFromQuiz(Long userId, List<WordAnswerDto> answers) {
        List<String> allWords = answers.stream().map(WordAnswerDto::getWord)
                .map(w -> w == null ? "" : w.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        int n = allWords.size();
        if (n == 0) {
            return new EstimateResultDto(0, 0, 0, "初级");
        }

        // 拉取这些词的词频排名
        List<WordEntry> entries = wordRepo.findByWordIn(allWords);
        // 构建 word -> rank 映射，未知词给较低权重（按总词表最大排名+缓冲）
        int defaultRank = TOTAL_VOCAB + 1000;
        var rankByWord = entries.stream().collect(Collectors.toMap(
                e -> e.getWord().toLowerCase(Locale.ROOT),
                WordEntry::getWordRank,
                (a,b) -> Math.min(a,b)
        ));

        // 计算每个作答的权重：rank 越大（越难/越罕见），权重越大。
        // 使用对数变换避免过于极端：weight = log(1 + rank)
        List<Double> weights = new ArrayList<>(n);
        List<Integer> knownFlags = new ArrayList<>(n);
        for (WordAnswerDto a : answers) {
            String w = a.getWord() == null ? "" : a.getWord().trim().toLowerCase(Locale.ROOT);
            int rank = rankByWord.getOrDefault(w, defaultRank);
            double weight = Math.log(1.0 + Math.max(1, rank));
            weights.add(weight);
            knownFlags.add(a.isKnown() ? 1 : 0);
        }

        // 加权正确率
        double weightSum = 0.0;
        double weightedKnown = 0.0;
        for (int i = 0; i < n; i++) {
            weightSum += weights.get(i);
            weightedKnown += weights.get(i) * knownFlags.get(i);
        }
        double pWeighted = weightSum > 0 ? (weightedKnown / weightSum) : 0.0;

        // 点估计
        int estimatePoint = (int) Math.round(pWeighted * TOTAL_VOCAB);

        // Bootstrap 置信区间（百分位数法）
        int B = Math.min(1000, Math.max(200, 50 * (int) Math.ceil(Math.log(n + 2))));
        List<Integer> bootstrapEstimates = new ArrayList<>(B);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int b = 0; b < B; b++) {
            double ws = 0.0;
            double wk = 0.0;
            for (int i = 0; i < n; i++) {
                int idx = rnd.nextInt(n);
                ws += weights.get(idx);
                wk += weights.get(idx) * knownFlags.get(idx);
            }
            double pb = ws > 0 ? (wk / ws) : 0.0;
            bootstrapEstimates.add((int) Math.round(pb * TOTAL_VOCAB));
        }
        bootstrapEstimates.sort(Comparator.naturalOrder());
        int ciLow = percentile(bootstrapEstimates, 2.5);
        int ciHigh = percentile(bootstrapEstimates, 97.5);

        // 等级按点估计占比划分
        double score = pWeighted;
        String level;
        if (score < 0.3)          level = "初级";
        else if (score < 0.5)     level = "中级";
        else if (score < 0.75)    level = "高级";
        else                      level = "近母语";

        return new EstimateResultDto(estimatePoint, ciLow, ciHigh, level);
    }

    private int percentile(List<Integer> sorted, double p) {
        if (sorted.isEmpty()) return 0;
        double rank = (p / 100.0) * (sorted.size() - 1);
        int lo = (int) Math.floor(rank);
        int hi = (int) Math.ceil(rank);
        if (lo == hi) return sorted.get(lo);
        double frac = rank - lo;
        return (int) Math.round(sorted.get(lo) * (1 - frac) + sorted.get(hi) * frac);
    }

    /**
     * 统计交集大小
     */
    private int overlap(Set<String> tokens, java.util.Set<String> dict) {
        int cnt = 0;
        for (String t : tokens) {
            if (dict.contains(t)) cnt++;
        }
        return cnt;
    }
}
