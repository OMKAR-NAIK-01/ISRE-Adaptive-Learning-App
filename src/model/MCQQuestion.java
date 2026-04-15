package model;

import java.util.List;

public class MCQQuestion extends Question {
    private List<String> options;
    private String correctAnswer;

    // Updated constructor to pass all the new metadata to the parent
    public MCQQuestion(String subject, String topic, String subTopic, int difficulty, 
                       String questionText, List<String> options, String correctAnswer) {
        super(subject, topic, subTopic, difficulty, questionText);
        this.options = options;
        this.correctAnswer = correctAnswer;
    }

    public List<String> getOptions() {
        return options;
    }

    @Override
    public boolean checkAnswer(String studentAnswer) {
        return this.correctAnswer.equalsIgnoreCase(studentAnswer.trim());
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }
}