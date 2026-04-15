package ui;

import model.LearningSession;
import model.MCQQuestion;
import model.Question;
import engine.AdaptiveEngine;
import engine.RecommendationEngine;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;

public class QuizScreen extends JPanel {

    private MainFrame mainFrame;
    private AdaptiveEngine engine;
    private Question currentQuestion;
    private int correctAnswers = 0;
    private int totalAnswers = 0;

    private JLabel headerLabel;
    private JLabel questionLabel;
    private JPanel optionsPanel;
    private ButtonGroup optionsGroup;
    private JButton nextButton;

    public QuizScreen(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 250, 252));

        // Header (Shows live Adaptive status)
        headerLabel = new JLabel("", SwingConstants.CENTER);
        headerLabel.setForeground(Color.BLUE);
        add(headerLabel, BorderLayout.NORTH);

        // Central Panel for Question + Options
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        questionLabel.setForeground(new Color(15, 23, 42));
        centerPanel.add(questionLabel, BorderLayout.NORTH);

        optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setOpaque(false);
        optionsGroup = new ButtonGroup();
        centerPanel.add(optionsPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Button
        nextButton = new JButton("Submit Answer");
        nextButton.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE,
                "arc: 12; background: #0EA5E9; foreground: #ffffff; font: bold");
        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(nextButton);
        add(bottomPanel, BorderLayout.SOUTH);

        nextButton.addActionListener(e -> handleNextAction());
    }

    public void startAdaptiveQuiz(LearningSession session, Map<String, List<Question>> bank) {
        this.engine = new AdaptiveEngine(session, bank);
        this.correctAnswers = 0;
        this.totalAnswers = 0;
        loadNextQuestion();
    }

    private void loadNextQuestion() {
        currentQuestion = engine.getNextQuestion();

        if (currentQuestion == null) {
            // Save the score before exiting!
            if (totalAnswers > 0) {
                int percentage = (int) (((double) correctAnswers / totalAnswers) * 100);
                model.Student student = (model.Student) mainFrame.getLoggedInUser();
                student.updateScore(engine.getSession().getSubTopic(), percentage);

                // NEW: Generate and save the actionable checklist immediately!
                student.setActionPlan(RecommendationEngine.generateActionPlan(student));

                // Save to the .dat file so memory persists!
                storage.DataHandler.saveUsers(mainFrame.getDatabase());
            }

            JOptionPane.showMessageDialog(this, "Session Complete! Check Dashboard for recommendations.");
            mainFrame.navigateTo("DASHBOARD");
            return;
        }

        // Update UI with the new intelligent data
        LearningSession session = engine.getSession();
        headerLabel.setText(String.format("Mode: %s | Topic: %s | Current Difficulty Level: %d",
                session.getGoal(), session.getSubTopic(), session.getCurrentDifficulty()));

        MCQQuestion mcq = (MCQQuestion) currentQuestion;
        questionLabel.setText(mcq.getQuestionText());

        optionsPanel.removeAll();
        optionsGroup = new ButtonGroup();

        for (String option : mcq.getOptions()) {
            JRadioButton rb = new JRadioButton(option);
            rb.setOpaque(false);
            rb.setForeground(Color.DARK_GRAY);
            rb.setActionCommand(option);
            optionsGroup.add(rb);
            optionsPanel.add(rb);
        }

        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void handleNextAction() {
        ButtonModel selectedModel = optionsGroup.getSelection();
        if (selectedModel == null) {
            JOptionPane.showMessageDialog(this, "Please select an answer!");
            return;
        }

        String studentAnswer = selectedModel.getActionCommand();

        // Let the Adaptive Engine process it!
        boolean isCorrect = engine.processAnswer(currentQuestion, studentAnswer);

        // Track for final score
        totalAnswers++;
        if (isCorrect)
            correctAnswers++;

        // If in Practice mode, give instant feedback!
        if (engine.getSession().getGoal().equals("Practice")) {
            if (isCorrect) {
                JOptionPane.showMessageDialog(this, "✅ Correct! Increasing difficulty...", "Feedback",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                // FIXED UI: Using HTML to force word-wrap and fetching the actual text!
                String actualAnswer = ((MCQQuestion) currentQuestion).getCorrectAnswer();
                String msg = "<html><body style='width: 250px;'>" +
                        "<b>❌ Incorrect.</b><br><br>" +
                        "The correct answer was: <font color='green'>" + actualAnswer + "</font>.<br><br>" +
                        "<i>Adjusting difficulty down...</i>" +
                        "</body></html>";
                JOptionPane.showMessageDialog(this, msg, "Feedback", JOptionPane.ERROR_MESSAGE);
            }
        }

        loadNextQuestion(); // Get the next adapted question
    }
}