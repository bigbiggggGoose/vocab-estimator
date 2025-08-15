package com.example.vocabestimator.model;

import jakarta.persistence.*;

@Entity
@Table(name = "word_entry")
public class WordEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String word;

    @Column(name = "source_list", nullable = false)
    private String sourceList;

    @Column(name = "word_rank", nullable = false)
    private int wordRank;   // 对应数据库的 word_rank 列

    // 构造器、getter、setter…

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getSourceList() {
        return sourceList;
    }

    public void setSourceList(String sourceList) {
        this.sourceList = sourceList;
    }

    public int getWordRank() {
        return wordRank;
    }

    public void setWordRank(int wordRank) {
        this.wordRank = wordRank;
    }
}
