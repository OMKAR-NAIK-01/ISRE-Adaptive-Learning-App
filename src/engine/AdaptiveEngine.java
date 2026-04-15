package engine;

import model.LearningSession;
import model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class AdaptiveEngine {
    
    private LearningSession session;
    private List<Question> availableQuestions;
    private List<Question> askedQuestions;

    public AdaptiveEngine(LearningSession session, Map<String, List<Question>> questionBank) {
        this.session = session;
        this.askedQuestions = new ArrayList<>();
        
        // Grab all questions for the chosen subject
        List<Question> allSubjectQuestions = questionBank.getOrDefault(session.getSubject(), new ArrayList<>());
        
        // Copy them into our active pool and shuffle so the quiz is different every time
        this.availableQuestions = new ArrayList<>(allSubjectQuestions);
        Collections.shuffle(this.availableQuestions);
    }

    /**
     * Searches the question pool for the NEXT question that exactly matches 
     * the current Topic, SubTopic, and Adaptive Difficulty.
     */
    public Question getNextQuestion() {
        // First try to find a perfect match
        for (Question q : availableQuestions) {
            if (!askedQuestions.contains(q) &&
                q.getTopic().equalsIgnoreCase(session.getTopic()) &&
                q.getSubTopic().equalsIgnoreCase(session.getSubTopic()) &&
                q.getDifficulty() == session.getCurrentDifficulty()) {
                
                askedQuestions.add(q);
                return q; // Perfect match found!
            }
        }

        // Fallback: If we run out of questions at the specific difficulty level, 
        // just give them any remaining question for that SubTopic.
        for (Question q : availableQuestions) {
            if (!askedQuestions.contains(q) &&
                q.getTopic().equalsIgnoreCase(session.getTopic()) &&
                q.getSubTopic().equalsIgnoreCase(session.getSubTopic())) {
                
                askedQuestions.add(q);
                return q;
            }
        }

        return null; // Return null if there are absolutely no questions left
    }

    /**
     * Checks the answer and tells the session to adapt.
     */
    public boolean processAnswer(Question question, String studentAnswer) {
        boolean isCorrect = question.checkAnswer(studentAnswer);
        session.adjustDifficulty(isCorrect); // The AI magic happens here
        return isCorrect;
    }

    public LearningSession getSession() {
        return session;
    }
}
