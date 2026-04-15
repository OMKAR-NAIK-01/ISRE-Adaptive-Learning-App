package model;

import java.io.Serializable;

public class RecommendationItem implements Serializable {
    private String topic;
    private String description;
    private boolean isCompleted;
    private String status; // "WEAK", "MODERATE", "STRONG"

    public RecommendationItem(String topic, String description, boolean isCompleted, String status) {
        this.topic = topic;
        this.description = description;
        this.isCompleted = isCompleted;
        this.status = status;
    }

    public String getTopic() { return topic; }
    public String getDescription() { return description; }
    public boolean isCompleted() { return isCompleted; }
    public String getStatus() { return status; }

    public void setCompleted(boolean completed) {
        this.isCompleted = completed;
    }
}
