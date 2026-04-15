package model;

public class LearningSession {
    private String subject;
    private String topic;
    private String subTopic;
    private int currentDifficulty;
    private String goal; // e.g., "Practice" or "Test"

    public LearningSession(String subject, String topic, String subTopic, int startingDifficulty, String goal) {
        this.subject = subject;
        this.topic = topic;
        this.subTopic = subTopic;
        this.currentDifficulty = startingDifficulty;
        this.goal = goal;
    }

    // Getters
    public String getSubject() { return subject; }
    public String getTopic() { return topic; }
    public String getSubTopic() { return subTopic; }
    public int getCurrentDifficulty() { return currentDifficulty; }
    public String getGoal() { return goal; }

    /**
     * This is the core Adaptive Logic!
     * It safely bumps difficulty up or down between 1 (Easy) and 3 (Hard).
     */
    public void adjustDifficulty(boolean answeredCorrectly) {
        // If it's a strict Test, we do NOT adapt. We stay at the chosen difficulty.
        if (goal.equalsIgnoreCase("Test")) {
            return; 
        }

        // If Practice Mode, we adapt!
        if (answeredCorrectly && currentDifficulty < 3) {
            currentDifficulty++; // Level Up!
            System.out.println("Correct! Upgrading difficulty to: " + currentDifficulty);
        } else if (!answeredCorrectly && currentDifficulty > 1) {
            currentDifficulty--; // Level Down!
            System.out.println("Incorrect. Downgrading difficulty to: " + currentDifficulty);
        }
    }
}
