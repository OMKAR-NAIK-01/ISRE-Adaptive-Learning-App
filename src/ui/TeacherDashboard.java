package ui;

import com.formdev.flatlaf.FlatClientProperties;
import model.Classroom;
import model.MCQQuestion;
import model.Question;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.List;

public class TeacherDashboard extends JPanel {

    private MainFrame mainFrame;
    private JComboBox<String> classroomDropdown;
    private DefaultComboBoxModel<String> dropdownModel;

    public TeacherDashboard(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252)); // Very soft slate-gray

        // --- 1. LEFT SIDEBAR (The Command Center) ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(255, 255, 255)); // Crisp Pure White
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel logo = new JLabel("ISRE ADMIN");
        logo.setFont(new Font("Monospaced", Font.BOLD, 24));
        logo.setForeground(new Color(15, 23, 42)); // Deep Navy/Slate
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        dropdownModel = new DefaultComboBoxModel<>();
        classroomDropdown = new JComboBox<>(dropdownModel);
        classroomDropdown.setMaximumSize(new Dimension(220, 35));
        classroomDropdown.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton createClassButton = new JButton("+ New Classroom");
        createClassButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #6366F1; foreground: #ffffff; font: bold"); // Indigo Primary
        createClassButton.setMaximumSize(new Dimension(220, 35));
        createClassButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton viewPerformanceButton = new JButton("View Analytics");
        viewPerformanceButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        viewPerformanceButton.setForeground(Color.DARK_GRAY);
        viewPerformanceButton.setMaximumSize(new Dimension(220, 35));
        viewPerformanceButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        viewPerformanceButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                viewPerformanceButton.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                viewPerformanceButton.setForeground(Color.DARK_GRAY);
            }
        });

        JButton logoutButton = new JButton("Logout");
        logoutButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        logoutButton.setForeground(new Color(255, 85, 85)); // Soft Red
        logoutButton.setMaximumSize(new Dimension(220, 35));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(40));
        JLabel activeClassroomLabel = new JLabel("Active Classroom:");
        activeClassroomLabel.setForeground(Color.DARK_GRAY);
        sidebar.add(activeClassroomLabel);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(classroomDropdown);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(createClassButton);
        sidebar.add(Box.createVerticalGlue()); // Pushes everything below this to the bottom
        sidebar.add(viewPerformanceButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // --- 2. MAIN STAGE (The Creation Hub) ---
        JPanel mainStage = new JPanel(new BorderLayout());
        mainStage.setOpaque(false);
        mainStage.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Simulated Glassmorphic Container
        JPanel glassPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Semi-transparent background
                g2.setColor(new Color(255, 255, 255, 220)); 
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                // Subtle glowing border
                g2.setColor(new Color(203, 213, 225, 150));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 20, 20));
                g2.dispose();
            }
        };
        glassPanel.setOpaque(false);
        glassPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel formTitle = new JLabel("Adaptive Question Forge");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        formTitle.setForeground(new Color(15, 23, 42)); // Deep Navy/Slate
        glassPanel.add(formTitle, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // SMART GROUPING: Horizontal Top Row
        JTextField subjectField = new JTextField(); subjectField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Subject");
        JTextField topicField = new JTextField(); topicField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Topic");
        JTextField subTopicField = new JTextField(); subTopicField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Subtopic");
        
        JPanel topRow = new JPanel(new GridLayout(1, 3, 15, 0));
        topRow.setOpaque(false);
        topRow.add(subjectField); topRow.add(topicField); topRow.add(subTopicField);
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(topRow, gbc);

        // VISUAL DIFFICULTY: Pill Buttons
        JPanel diffPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        diffPanel.setOpaque(false);
        JLabel diffLabel = new JLabel("Difficulty Level:");
        diffLabel.setForeground(Color.DARK_GRAY);
        diffPanel.add(diffLabel);
        JToggleButton btnEasy = new JToggleButton("1 - Easy");
        JToggleButton btnMed = new JToggleButton("2 - Medium");
        JToggleButton btnHard = new JToggleButton("3 - Hard");
        ButtonGroup diffGroup = new ButtonGroup();
        diffGroup.add(btnEasy); diffGroup.add(btnMed); diffGroup.add(btnHard);
        
        java.awt.event.ItemListener diffListener = e -> {
            JToggleButton b = (JToggleButton) e.getItem();
            b.putClientProperty(FlatClientProperties.OUTLINE, b.isSelected() ? new Color(0, 240, 255) : null);
        };
        btnEasy.addItemListener(diffListener);
        btnMed.addItemListener(diffListener);
        btnHard.addItemListener(diffListener);

        btnEasy.setSelected(true); // Default
        diffPanel.add(btnEasy); diffPanel.add(btnMed); diffPanel.add(btnHard);
        
        gbc.gridy = 1;
        formPanel.add(diffPanel, gbc);

        // DYNAMIC INPUTS & KILLER FEATURE: Question Area + AI Spark
        JPanel questionHeader = new JPanel(new BorderLayout());
        questionHeader.setOpaque(false);
        JLabel qTextLabel = new JLabel("Question Text:");
        qTextLabel.setForeground(Color.DARK_GRAY);
        questionHeader.add(qTextLabel, BorderLayout.WEST);
        


        JTextArea questionArea = new JTextArea(3, 20);
        questionArea.setLineWrap(true); questionArea.setWrapStyleWord(true);
        JScrollPane questionScroll = new JScrollPane(questionArea);
        questionScroll.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        gbc.gridy = 2;
        formPanel.add(questionHeader, gbc);
        gbc.gridy = 3; gbc.ipady = 30; // Make taller
        formPanel.add(questionScroll, gbc);
        gbc.ipady = 0;

        // FRICTION REMOVAL: Radio Buttons next to Options
        gbc.gridy = 4;
        JLabel answersLabel = new JLabel("Answers (Select the correct one):");
        answersLabel.setForeground(Color.DARK_GRAY);
        formPanel.add(answersLabel, gbc);

        JTextField opt1Field = new JTextField(); JRadioButton r1 = new JRadioButton(); r1.setSelected(true);
        JTextField opt2Field = new JTextField(); JRadioButton r2 = new JRadioButton();
        JTextField opt3Field = new JTextField(); JRadioButton r3 = new JRadioButton();
        JTextField opt4Field = new JTextField(); JRadioButton r4 = new JRadioButton();
        
        ButtonGroup correctGroup = new ButtonGroup();
        correctGroup.add(r1); correctGroup.add(r2); correctGroup.add(r3); correctGroup.add(r4);

        gbc.gridwidth = 1;
        addOptionRow(formPanel, opt1Field, r1, 5, gbc);
        addOptionRow(formPanel, opt2Field, r2, 6, gbc);
        addOptionRow(formPanel, opt3Field, r3, 7, gbc);
        addOptionRow(formPanel, opt4Field, r4, 8, gbc);

        glassPanel.add(formPanel, BorderLayout.CENTER);
        mainStage.add(glassPanel, BorderLayout.CENTER);

        // --- 3. ACTION BAR REFINEMENT ---
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionBar.setOpaque(false);
        actionBar.setBorder(new EmptyBorder(20, 0, 0, 0));

        JButton bulkUploadButton = new JButton("Bulk Upload CSV");
        bulkUploadButton.putClientProperty(FlatClientProperties.BUTTON_TYPE, "outline"); // Ghost Button!
        
        JButton saveButton = new JButton("Save Question");
        // Solid Gradient-style Primary Button
        saveButton.putClientProperty(FlatClientProperties.STYLE, "arc: 12; margin: 8,24,8,24; background: #0EA5E9; foreground: #ffffff; font: bold $h4.font"); // Sky Blue

        actionBar.add(bulkUploadButton);
        actionBar.add(saveButton);
        
        mainStage.add(actionBar, BorderLayout.SOUTH);
        add(mainStage, BorderLayout.CENTER);

        // --- CLEANER FIX: Enforce Light Theme on all Input Fields globally for this panel ---
        for (JComponent input : Arrays.asList(classroomDropdown, subjectField, topicField, subTopicField, questionArea, opt1Field, opt2Field, opt3Field, opt4Field)) {
            input.setBackground(Color.WHITE);
            input.setForeground(Color.DARK_GRAY);
        }

        // --- ACTIONS ---



        createClassButton.addActionListener(e -> {
            String classId = JOptionPane.showInputDialog(this, "Enter a unique Classroom ID:");
            if (classId == null || classId.trim().isEmpty()) return;
            String pass = JOptionPane.showInputDialog(this, "Set a password for students to join:");
            if (pass == null || pass.trim().isEmpty()) return;

            if (mainFrame.getClassroomManager().createClassroom(classId, pass, mainFrame.getLoggedInUser())) {
                JOptionPane.showMessageDialog(this, "Classroom '" + classId + "' created!");
                refreshClassroomDropdown();
            } else {
                JOptionPane.showMessageDialog(this, "Classroom ID already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        saveButton.addActionListener(e -> {
            String selectedClass = (String) classroomDropdown.getSelectedItem();
            if (selectedClass == null || selectedClass.equals("No Classrooms Joined")) {
                JOptionPane.showMessageDialog(this, "Please select an Active Classroom from the sidebar first!");
                return;
            }

            if (subjectField.getText().isEmpty() || questionArea.getText().isEmpty() || opt1Field.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all core fields!");
                return;
            }

            int diff = btnEasy.isSelected() ? 1 : btnMed.isSelected() ? 2 : 3;
            
            // UX WIN: Figure out the correct answer directly from the radio buttons!
            String correctText = r1.isSelected() ? opt1Field.getText().trim() :
                                 r2.isSelected() ? opt2Field.getText().trim() :
                                 r3.isSelected() ? opt3Field.getText().trim() : 
                                 opt4Field.getText().trim();

            MCQQuestion newQuestion = new MCQQuestion(
                    subjectField.getText().trim(), topicField.getText().trim(), subTopicField.getText().trim(),
                    diff, questionArea.getText().trim(),
                    Arrays.asList(opt1Field.getText().trim(), opt2Field.getText().trim(), opt3Field.getText().trim(), opt4Field.getText().trim()),
                    correctText
            );

            Classroom activeClass = mainFrame.getClassroomManager().getClassroom(selectedClass);
            activeClass.addQuestion(newQuestion);
            mainFrame.getClassroomManager().saveData();

            JOptionPane.showMessageDialog(this, "Question saved to " + selectedClass + "!");
            questionArea.setText(""); opt1Field.setText(""); opt2Field.setText(""); 
            opt3Field.setText(""); opt4Field.setText("");
        });

        bulkUploadButton.addActionListener(e -> {
            String selectedClass = (String) classroomDropdown.getSelectedItem();
            if (selectedClass == null || selectedClass.equals("No Classrooms Joined")) {
                JOptionPane.showMessageDialog(this, "Please select an Active Classroom from the sidebar first!");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File selectedFile = fileChooser.getSelectedFile();
                java.util.List<Question> newQuestions = storage.QuestionLoader.loadBulkQuestions(selectedFile);
                if (newQuestions != null && !newQuestions.isEmpty()) {
                    Classroom activeClass = mainFrame.getClassroomManager().getClassroom(selectedClass);
                    activeClass.addQuestions(newQuestions);
                    mainFrame.getClassroomManager().saveData();
                    JOptionPane.showMessageDialog(this, "Successfully uploaded " + newQuestions.size() + " questions to " + selectedClass + "!");
                } else {
                    JOptionPane.showMessageDialog(this, "No valid questions found in the selected CSV.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        viewPerformanceButton.addActionListener(e -> {
            String selectedClass = (String) classroomDropdown.getSelectedItem();
            if (selectedClass == null || selectedClass.equals("No Classrooms Joined")) {
                JOptionPane.showMessageDialog(this, "Please select a classroom first!");
                return;
            }

            model.Classroom activeClass = mainFrame.getClassroomManager().getClassroom(selectedClass);
            java.util.List<String> studentUsernames = activeClass.getStudentUsernames();

            if (studentUsernames.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No students have joined this classroom yet.");
                return;
            }

            class PerformanceRecord {
                String name; String subtopic; int score; String status;
                PerformanceRecord(String n, String sub, int sc, String st) {
                    name = n; subtopic = sub; score = sc; status = st;
                }
            }
            
            java.util.List<PerformanceRecord> allRecords = new java.util.ArrayList<>();
            java.util.Map<String, model.User> db = mainFrame.getDatabase();
            
            for (String username : studentUsernames) {
                model.Student student = (model.Student) db.get(username);
                if (student == null) continue;
                
                java.util.Map<String, Integer> scores = student.getTopicScores();
                
                if (scores == null || scores.isEmpty()) {
                    allRecords.add(new PerformanceRecord(username, "No Tests Taken", 0, "Pending"));
                } else {
                    for (java.util.Map.Entry<String, Integer> entry : scores.entrySet()) {
                        String subtopic = entry.getKey();
                        int score = entry.getValue();
                        String status;

                        // Check Student's Personal Progress (The Sync Feature!)
                        boolean isSelfStudied = false;
                        if (student.getActionPlan() != null) {
                            for (model.RecommendationItem item : student.getActionPlan()) {
                                if (item.getTopic().equals(subtopic) && item.isCompleted()) {
                                    isSelfStudied = true;
                                    break;
                                }
                            }
                        }

                        // Determine 3-Tier Status + Apply Override
                        if (isSelfStudied && score < 75) {
                            status = "✅ Improved (Self-Studied)";
                        } else if (score < 50) {
                            status = "❗ Weak";
                        } else if (score < 75) {
                            status = "⚠ Moderate";
                        } else {
                            status = "✅ Strong";
                        }

                        allRecords.add(new PerformanceRecord(username, subtopic, score, status));
                    }
                }
            }

            // UI Setup with Dark Mode Styling
            JPanel analyticsPanel = new JPanel(new BorderLayout(10, 10));
            analyticsPanel.setOpaque(false);
            
            JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            controlPanel.setOpaque(false);
            
            JTextField searchField = new JTextField(10);
            JComboBox<String> scoreFilterBox = new JComboBox<>(new String[]{"All Categories", "Weak (<50)", "Moderate (50-74)", "Strong/Improved"});
            JComboBox<String> sortBox = new JComboBox<>(new String[]{"Sort by Name", "Score: High to Low", "Score: Low to High"});
            
            JButton applyFiltersBtn = new JButton("Apply Filters");
            applyFiltersBtn.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 8; background: #00F0FF; foreground: #000000; font: bold");

            controlPanel.add(new JLabel("Search Name:")); controlPanel.add(searchField);
            controlPanel.add(new JLabel("Filter:")); controlPanel.add(scoreFilterBox);
            controlPanel.add(new JLabel("Sort:")); controlPanel.add(sortBox);
            controlPanel.add(applyFiltersBtn);

            String[] columnNames = {"Student Name", "Subtopic", "Raw Score (%)", "Actionable Status"};
            javax.swing.table.DefaultTableModel tableModel = new javax.swing.table.DefaultTableModel(columnNames, 0);
            JTable table = new JTable(tableModel);
            table.setEnabled(false);
            table.setRowHeight(30);
            table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
            
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.putClientProperty(com.formdev.flatlaf.FlatClientProperties.STYLE, "arc: 12");
            
            analyticsPanel.add(controlPanel, BorderLayout.NORTH);
            analyticsPanel.add(scrollPane, BorderLayout.CENTER);
            analyticsPanel.setPreferredSize(new Dimension(850, 450));

            // Logic to update table based on UI controls using Java 8 Streams
            Runnable updateTable = () -> {
                tableModel.setRowCount(0);
                String searchText = searchField.getText().toLowerCase();
                int filterIndex = scoreFilterBox.getSelectedIndex();
                int sortIndex = sortBox.getSelectedIndex();

                java.util.List<PerformanceRecord> filteredList = allRecords.stream()
                    .filter(r -> r.name.toLowerCase().contains(searchText))
                    .filter(r -> { 
                        if (filterIndex == 1) return r.status.equals("❗ Weak");
                        if (filterIndex == 2) return r.status.equals("⚠ Moderate");
                        if (filterIndex == 3) return r.status.contains("Strong") || r.status.contains("Improved");
                        return true; 
                    })
                    .sorted((rec1, rec2) -> {
                        if (sortIndex == 1) return Integer.compare(rec2.score, rec1.score);
                        if (sortIndex == 2) return Integer.compare(rec1.score, rec2.score);
                        return rec1.name.compareToIgnoreCase(rec2.name);
                    })
                    .collect(java.util.stream.Collectors.toList());

                for (PerformanceRecord r : filteredList) {
                    tableModel.addRow(new Object[]{r.name, r.subtopic, r.score + "%", r.status});
                }
            };

            updateTable.run(); // Run once to populate
            applyFiltersBtn.addActionListener(event -> updateTable.run());

            JOptionPane.showMessageDialog(this, analyticsPanel, "Classroom Analytics: " + selectedClass, JOptionPane.PLAIN_MESSAGE);
        });

        logoutButton.addActionListener(e -> {
            mainFrame.setLoggedInUser(null);
            mainFrame.navigateTo("LOGIN");
        });
    }

    // Helper to neatly lay out an option text field next to its radio button
    private void addOptionRow(JPanel panel, JTextField field, JRadioButton radio, int row, GridBagConstraints gbc) {
        JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
        rowPanel.setOpaque(false);
        rowPanel.add(radio, BorderLayout.WEST);
        rowPanel.add(field, BorderLayout.CENTER);
        
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 1.0;
        panel.add(rowPanel, gbc);
    }

    public void refreshClassroomDropdown() {
        dropdownModel.removeAllElements();
        model.User currentUser = mainFrame.getLoggedInUser();
        if (currentUser != null && !currentUser.getJoinedClassrooms().isEmpty()) {
            for (String classId : currentUser.getJoinedClassrooms()) dropdownModel.addElement(classId);
        } else {
            dropdownModel.addElement("No Classrooms Joined");
        }
    }
}