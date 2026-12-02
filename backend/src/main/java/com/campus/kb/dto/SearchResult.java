package com.campus.kb.dto;

public class SearchResult {

    private Long id;
    private String title;
    private String question;
    private String answer;
    private String category;
    private int score;

    public SearchResult() {
    }

    public SearchResult(Long id, String title, String question, String answer, String category, int score) {
        this.id = id;
        this.title = title;
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.score = score;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
