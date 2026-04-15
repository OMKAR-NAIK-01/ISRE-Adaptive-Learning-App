package engine;

import model.Question;
import model.Student;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

// Implementing Runnable makes this a threadable task (Hits Module 4 of your syllabus!)
public class QuizEvaluator implements Runnable {

    private Student student;
    private List<Question> questions;
    private List<String> studentAnswers;

    public QuizEvaluator(Student student, List<Question> questions, List<String> studentAnswers) {
        this.student = student;
        this.questions = questions;
        this.studentAnswers = studentAnswers;
    }

    @Override
    public void run() {
        System.out.println("Started grading for " + student.getUsername() + " on " + Thread.currentThread().getName());

        // Simulating the time it takes an engine to process complex answers
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            System.err.println("Thread interrupted!");
        }

        Map<String, Integer> correctPerTopic = new HashMap<>();
        Map<String, Integer> totalPerTopic = new HashMap<>();

        // Grade each question
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String topic = q.getTopic();
            String answer = i < studentAnswers.size() ? studentAnswers.get(i) : "";

            // Initialize topic tracking if not present
            totalPerTopic.put(topic, totalPerTopic.getOrDefault(topic, 0) + 1);

            // Polymorphism in action: checkAnswer() behaves differently depending on
            // Question type
            if (q.checkAnswer(answer)) {
                correctPerTopic.put(topic, correctPerTopic.getOrDefault(topic, 0) + 1);
            }
        }

        // Calculate percentage for each topic and update the student's profile securely
        synchronized (student) { // Thread Safety: Ensure only one thread updates a student at a time
            for (String topic : totalPerTopic.keySet()) {
                int correct = correctPerTopic.getOrDefault(topic, 0);
                int total = totalPerTopic.get(topic);
                int percentage = (int) (((double) correct / total) * 100);
                student.updateScore(topic, percentage);
            }
        }

        System.out.println("Finished grading for " + student.getUsername());
    }
}