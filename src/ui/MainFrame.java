package ui;

import storage.QuestionLoader;
import model.Question;
import java.util.List;

import model.User;

import model.Student;
import storage.DataHandler;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class MainFrame extends JFrame {

    // CardLayout lets us swap between different screens (Login, Dashboard, etc.)
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private QuizScreen quizScreen;

    // Our central database loaded from the .dat file
    private Map<String, List<Question>> questionBank;
    private Map<String, User> userDatabase;
    private User loggedInUser;
    private engine.ClassroomManager classroomManager;

    public MainFrame() {
        // 1. Load the data when the app opens
        userDatabase = DataHandler.loadUsers();
        questionBank = QuestionLoader.loadQuestionsBySubject();
        classroomManager = new engine.ClassroomManager();
        // 2. Setup the main window
        setTitle("Intelligent Study Recommendation Engine");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centers the window on your screen

        // 3. Setup the CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // 4. Add the screens to the deck
        quizScreen = new QuizScreen(this);
        mainPanel.add(new LoginScreen(this), "LOGIN");
        mainPanel.add(new DashboardScreen(this), "DASHBOARD");
        mainPanel.add(quizScreen, "QUIZ");
        mainPanel.add(new TeacherDashboard(this), "TEACHER_DASHBOARD");

        // We will add the Dashboard and Quiz screens here later!

        add(mainPanel);

        // Show the login screen first
        cardLayout.show(mainPanel, "LOGIN");
    }

    // --- Helper Methods for our Screens to communicate ---

    public Map<String, User> getDatabase() {
        return userDatabase;
    }

    public void setLoggedInUser(User user) {
        this.loggedInUser = user;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public void navigateTo(String screenName) {
        cardLayout.show(mainPanel, screenName);
    }

    // Save data when closing the app
    @Override
    public void dispose() {
        DataHandler.saveUsers(userDatabase);
        super.dispose();
    }

    public QuizScreen getQuizScreen() {
        return quizScreen;
    }

    public Map<String, List<Question>> getQuestionBank() {
        return questionBank;
    }

    public void refreshQuestionBank() {
        questionBank = storage.QuestionLoader.loadQuestionsBySubject();
    }

    public engine.ClassroomManager getClassroomManager() {
        return classroomManager;
    }
}
