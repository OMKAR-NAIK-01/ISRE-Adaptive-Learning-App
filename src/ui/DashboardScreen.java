package ui;

import model.Classroom;
import model.LearningSession;
import model.Question;
import model.User;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DashboardScreen extends JPanel {

    private MainFrame mainFrame;
    private JComboBox<String> classroomDropdown;
    private DefaultComboBoxModel<String> dropdownModel;

    public DashboardScreen(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252)); // Very soft slate-gray

        // --- 1. LEFT SIDEBAR (The Navigation Center) ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(255, 255, 255)); // Crisp Pure White
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("ISRE STUDENT");
        logo.setFont(new Font("Monospaced", Font.BOLD, 24));
        logo.setForeground(new Color(15, 23, 42)); // Deep Navy/Slate
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        dropdownModel = new DefaultComboBoxModel<>();
        classroomDropdown = new JComboBox<>(dropdownModel);
        classroomDropdown.setMaximumSize(new Dimension(220, 35));
        classroomDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        classroomDropdown.setBackground(Color.WHITE);
        classroomDropdown.setForeground(new Color(15, 23, 42));

        JButton joinClassButton = new JButton("+ Join Classroom");
        joinClassButton.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 12; background: #6366F1; foreground: #ffffff; font: bold");
        joinClassButton.setMaximumSize(new Dimension(220, 35));
        joinClassButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton logoutButton = new JButton("Logout");
        logoutButton.putClientProperty(com.formdev.flatlaf.FlatClientProperties.BUTTON_TYPE, com.formdev.flatlaf.FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        logoutButton.setForeground(new Color(255, 85, 85)); // Soft Red
        logoutButton.setMaximumSize(new Dimension(220, 35));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(40));
        JLabel activeClassroomLabel = new JLabel("Active Classroom:");
        activeClassroomLabel.setForeground(new Color(15, 23, 42));
        activeClassroomLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(activeClassroomLabel);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(classroomDropdown);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(joinClassButton);
        sidebar.add(Box.createVerticalGlue()); // Pushes logout to bottom
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // --- 2. MAIN DASHBOARD AREA (Center) ---
        JPanel mainStage = new JPanel(new BorderLayout());
        mainStage.setOpaque(false);
        mainStage.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Glassmorphic Container
        JPanel glassPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Semi-transparent background
                g2.setColor(new Color(255, 255, 255, 220)); 
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                // Subtle glowing border
                g2.setColor(new Color(203, 213, 225, 150));
                g2.draw(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
                g2.dispose();
            }
        };
        glassPanel.setOpaque(false);
        glassPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Action Cards
        JPanel cardsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        cardsPanel.setOpaque(false);

        JButton takeQuizButton = new JButton("<html><div style='text-align: center;'>Take Adaptive<br>Quiz</div></html>");
        takeQuizButton.setPreferredSize(new Dimension(220, 140));
        takeQuizButton.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 12; background: #0EA5E9; foreground: #ffffff; font: bold +4"); 
        
        JButton viewRecsButton = new JButton("<html><div style='text-align: center;'>View Study<br>Recommendations</div></html>");
        viewRecsButton.setPreferredSize(new Dimension(220, 140));
        viewRecsButton.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 12; background: #6366F1; foreground: #ffffff; font: bold +4");

        cardsPanel.add(takeQuizButton);
        cardsPanel.add(viewRecsButton);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        
        JLabel welcomeBanner = new JLabel("Welcome back! Ready to learn?");
        welcomeBanner.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcomeBanner.setForeground(new Color(15, 23, 42));
        welcomeBanner.setBorder(BorderFactory.createEmptyBorder(0, 0, 40, 0));
        
        glassPanel.add(welcomeBanner, gbc);
        gbc.gridy = 1;
        glassPanel.add(cardsPanel, gbc);

        mainStage.add(glassPanel, BorderLayout.CENTER);
        add(mainStage, BorderLayout.CENTER);

        // --- BUTTON ACTIONS ---

        joinClassButton.addActionListener(e -> {
            String classId = JOptionPane.showInputDialog(this, "Enter Classroom ID (e.g., Java_101):");
            if (classId == null || classId.trim().isEmpty()) return;

            String pass = JOptionPane.showInputDialog(this, "Enter Classroom Password:");
            if (pass == null || pass.trim().isEmpty()) return;

            // Talk to the Engine to authenticate!
            boolean success = mainFrame.getClassroomManager().joinClassroom(classId, pass, mainFrame.getLoggedInUser());
            if (success) {
                JOptionPane.showMessageDialog(this, "Successfully joined " + classId + "!");
                refreshClassroomDropdown();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Classroom ID or Password.", "Join Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        takeQuizButton.addActionListener(e -> {
            String selectedClass = (String) classroomDropdown.getSelectedItem();
            if (selectedClass == null || selectedClass.equals("No Classrooms Joined")) {
                JOptionPane.showMessageDialog(this, "Please join a classroom first!");
                return;
            }

            // MAGIC HAPPENS HERE: We fetch the specific classroom's question bank!
            Classroom activeClass = mainFrame.getClassroomManager().getClassroom(selectedClass);
            Map<String, List<Question>> bank = activeClass.getQuestionBank();

            if (bank.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your teacher hasn't added any questions to this classroom yet!");
                return;
            }

            // Run the 5-Step Wizard
            String[] subjects = bank.keySet().toArray(new String[0]);
            String selectedSubject = (String) JOptionPane.showInputDialog(this, "What Subject?", "Step 1/5", JOptionPane.QUESTION_MESSAGE, null, subjects, subjects[0]);
            if (selectedSubject == null) return;

            Set<String> topics = new HashSet<>();
            for (Question q : bank.get(selectedSubject)) topics.add(q.getTopic());
            String selectedTopic = (String) JOptionPane.showInputDialog(this, "Which Topic?", "Step 2/5", JOptionPane.QUESTION_MESSAGE, null, topics.toArray(), topics.toArray()[0]);
            if (selectedTopic == null) return;

            Set<String> subTopics = new HashSet<>();
            for (Question q : bank.get(selectedSubject)) {
                if (q.getTopic().equals(selectedTopic)) subTopics.add(q.getSubTopic());
            }
            String selectedSub = (String) JOptionPane.showInputDialog(this, "Which Subtopic?", "Step 3/5", JOptionPane.QUESTION_MESSAGE, null, subTopics.toArray(), subTopics.toArray()[0]);
            if (selectedSub == null) return;

            String[] diffs = {"1 (Easy)", "2 (Medium)", "3 (Hard)"};
            String selectedDiff = (String) JOptionPane.showInputDialog(this, "Starting Difficulty:", "Step 4/5", JOptionPane.QUESTION_MESSAGE, null, diffs, diffs[0]);
            if (selectedDiff == null) return;
            int diffInt = Integer.parseInt(selectedDiff.substring(0, 1));

            String[] goals = {"Practice (Provides feedback)", "Test (Strict grading)"};
            String selectedGoal = (String) JOptionPane.showInputDialog(this, "Goal:", "Step 5/5", JOptionPane.QUESTION_MESSAGE, null, goals, goals[0]);
            if (selectedGoal == null) return;
            String goalStr = selectedGoal.startsWith("Practice") ? "Practice" : "Test";

            LearningSession session = new LearningSession(selectedSubject, selectedTopic, selectedSub, diffInt, goalStr);
            mainFrame.getQuizScreen().startAdaptiveQuiz(session, bank);
            mainFrame.navigateTo("QUIZ");
        });

        viewRecsButton.addActionListener(e -> {
            model.Student currentStudent = (model.Student) mainFrame.getLoggedInUser();
            List<model.RecommendationItem> checklist = currentStudent.getActionPlan();

            if (checklist == null || checklist.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Take a quiz first to generate your Action Plan!");
                return;
            }

            // 1. Create Main Panel & Progress Bar
            JPanel mainCoachPanel = new JPanel(new BorderLayout(10, 10));
            mainCoachPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            mainCoachPanel.setBackground(new Color(248, 250, 252));

            JProgressBar progressBar = new JProgressBar(0, 100);
            progressBar.setStringPainted(true);
            progressBar.setFont(new Font("Arial", Font.BOLD, 14));
            mainCoachPanel.add(progressBar, BorderLayout.NORTH);

            // 2. Dynamic Progress Updater Logic
            Runnable updateProgress = () -> {
                int total = checklist.size();
                int completed = 0;
                for (model.RecommendationItem item : checklist) {
                    if (item.isCompleted()) completed++;
                }
                int progress = total == 0 ? 0 : (completed * 100) / total;
                progressBar.setValue(progress);
            };

            // 3. Create the Checklist Panel
            JPanel checklistPanel = new JPanel();
            checklistPanel.setLayout(new BoxLayout(checklistPanel, BoxLayout.Y_AXIS));
            checklistPanel.setBackground(Color.WHITE);

            // Add categories (We pass the 'updateProgress' Runnable to the helper method!)
            addCategoryToPanel(checklistPanel, "❗ Focus Now (Weak)", checklist, "WEAK", currentStudent, updateProgress);
            addCategoryToPanel(checklistPanel, "⚠ Improve (Moderate)", checklist, "MODERATE", currentStudent, updateProgress);
            addCategoryToPanel(checklistPanel, "✅ Completed (Strong)", checklist, "STRONG", currentStudent, updateProgress);

            // Set initial progress
            updateProgress.run();

            // 4. Wrap and display
            JScrollPane scrollPane = new JScrollPane(checklistPanel);
            scrollPane.setPreferredSize(new Dimension(450, 300));
            mainCoachPanel.add(scrollPane, BorderLayout.CENTER);

            JOptionPane.showMessageDialog(this, mainCoachPanel, "Your Interactive Study Coach", JOptionPane.PLAIN_MESSAGE);
        });

        logoutButton.addActionListener(e -> {
            mainFrame.setLoggedInUser(null);
            mainFrame.navigateTo("LOGIN");
        });
    }

    // Call this to update the UI when the student joins a new class or logs in
    public void refreshClassroomDropdown() {
        dropdownModel.removeAllElements();
        User currentUser = mainFrame.getLoggedInUser();
        
        if (currentUser != null && !currentUser.getJoinedClassrooms().isEmpty()) {
            for (String classId : currentUser.getJoinedClassrooms()) {
                dropdownModel.addElement(classId);
            }
        } else {
            dropdownModel.addElement("No Classrooms Joined");
        }
    }

    // Helper method to group checkboxes cleanly by status
    private void addCategoryToPanel(JPanel panel, String title, List<model.RecommendationItem> checklist, String statusMatch, model.Student student, Runnable updateProgress) {
        boolean hasItems = false;
        JPanel categoryPanel = new JPanel();
        categoryPanel.setLayout(new BoxLayout(categoryPanel, BoxLayout.Y_AXIS));
        categoryPanel.setOpaque(false);
        
        JLabel header = new JLabel("<html><b><font color='blue'>" + title + "</font></b></html>");
        categoryPanel.add(header);
        categoryPanel.add(Box.createVerticalStrut(5));

        for (model.RecommendationItem item : checklist) {
            if (item.getStatus().equals(statusMatch)) {
                hasItems = true;
                JCheckBox checkBox = new JCheckBox(item.getDescription());
                checkBox.setOpaque(false);
                checkBox.setForeground(Color.DARK_GRAY);
                checkBox.setSelected(item.isCompleted());
                
                if (statusMatch.equals("STRONG")) checkBox.setEnabled(false);

                checkBox.addActionListener(ev -> {
                    item.setCompleted(checkBox.isSelected());
                    updateProgress.run(); // TRIGGER REAL-TIME UI UPDATE!
                    mainFrame.getClassroomManager().saveData(); 
                });

                categoryPanel.add(checkBox);
            }
        }

        if (hasItems) {
            panel.add(categoryPanel);
            panel.add(Box.createVerticalStrut(15));
        }
    }
}