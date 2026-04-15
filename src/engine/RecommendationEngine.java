package engine;

import model.RecommendationItem;
import model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecommendationEngine {

    public static List<RecommendationItem> generateActionPlan(Student student) {
        List<RecommendationItem> newPlan = new ArrayList<>();
        Map<String, Integer> scores = student.getTopicScores();

        // Grab their old plan so we don't uncheck boxes they already clicked!
        List<RecommendationItem> oldPlan = student.getActionPlan();

        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            String topic = entry.getKey();
            int score = entry.getValue();

            String description;
            String status;
            boolean isCompleted = false;

            if (score < 50) {
                status = "WEAK";
                description = "Revise core concepts and practice some questions on " + topic;
            } else if (score < 75) {
                status = "MODERATE";
                description = "Solve medium/hard level questions on " + topic;
            } else {
                status = "STRONG";
                description = topic + " Mastered!";
                isCompleted = true; // Auto-check mastered topics!
            }

            // SMART FEATURE: Check if they already manually completed this task in the past
            if (oldPlan != null) {
                for (RecommendationItem oldItem : oldPlan) {
                    if (oldItem.getTopic().equals(topic) && oldItem.isCompleted()
                            && oldItem.getStatus().equals(status)) {
                        isCompleted = true; // Keep it checked!
                    }
                }
            }

            newPlan.add(new RecommendationItem(topic, description, isCompleted, status));
        }

        return newPlan;
    }
}