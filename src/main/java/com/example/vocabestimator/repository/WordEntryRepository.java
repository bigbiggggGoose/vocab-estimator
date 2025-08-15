package com.example.vocabestimator.repository;

import com.example.vocabestimator.model.WordEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Collection;

public interface WordEntryRepository extends JpaRepository<WordEntry, Long> {
    /**
     * 查询所有单词字符串列表
     */
    @Query("SELECT w.word FROM WordEntry w")
    List<String> findAllWords();

    /**
     * 按来源统计条数
     */
    long countBySourceList(String sourceList);

    /**
     * 判断单词是否存在
     */
    boolean existsByWord(String word);

    /**
     * 按词频排名区间查询词表，用于分层
     */
    @Query("SELECT w.word FROM WordEntry w WHERE w.wordRank BETWEEN :start AND :end")
    List<String> findWordsByRankRange(@Param("start") int start, @Param("end") int end);

    /**
     * 批量根据单词查询实体（用于拿到词频排名等字段）
     */
    List<WordEntry> findByWordIn(Collection<String> words);

    /**
     * 统计某个词频区间的词数
     */
    @Query("SELECT COUNT(w) FROM WordEntry w WHERE w.wordRank BETWEEN :start AND :end")
    long countByRankRange(@Param("start") int start, @Param("end") int end);
}
