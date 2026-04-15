package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Inheritance: Student inherits all properties of User
public class Student extends User {
    
    // Stores the student's score for different topics (e.g., "OOP" -> 85)
    private Map<String, Integer> topicScores;
    private List<RecommendationItem> actionPlan;

    public Student(String username, String password) {
        super(username, password, "STUDENT"); // Hardcode the role for students
        this.topicScores = new HashMap<>();
        this.actionPlan = new ArrayList<>();
    }

    public void updateScore(String topic, int score) {
        topicScores.put(topic, score);
    }

    public Map<String, Integer> getTopicScores() {
        return topicScores;
    }

    public List<RecommendationItem> getActionPlan() {
        return actionPlan;
    }

    public void setActionPlan(List<RecommendationItem> actionPlan) {
        this.actionPlan = actionPlan;
    }
}