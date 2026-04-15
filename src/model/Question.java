package model;

import java.io.Serializable;

public abstract class Question implements Serializable {
    private String subject;    // e.g., "Java"
    private String topic;      // e.g., "OOP"
    private String subTopic;   // e.g., "Polymorphism"
    private int difficulty;    // 1 = Easy, 2 = Medium, 3 = Hard
    private String questionText;

    public Question(String subject, String topic, String subTopic, int difficulty, String questionText) {
        this.subject = subject;
        this.topic = topic;
        this.subTopic = subTopic;
        this.difficulty = difficulty;
        this.questionText = questionText;
    }

    // Getters for our new intelligent filtering system
    public String getSubject() { return subject; }
    public String getTopic() { return topic; }
    public String getSubTopic() { return subTopic; }
    public int getDifficulty() { return difficulty; }
    public String getQuestionText() { return questionText; }

    public abstract boolean checkAnswer(String studentAnswer);
}