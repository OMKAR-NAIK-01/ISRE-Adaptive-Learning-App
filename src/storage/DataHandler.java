package storage;

import model.User;
import model.Student;
import model.Teacher;
import model.Classroom;
import model.Question;
import model.MCQQuestion;
import model.RecommendationItem;

import java.sql.*;
import java.util.*;

public class DataHandler {

    // ==================== USER OPERATIONS ====================

    public static void saveUsers(Map<String, User> users) {
        String sql = "INSERT OR REPLACE INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (User user : users.values()) {
                pstmt.setString(1, user.getUsername());
                pstmt.setString(2, user.getPassword());
                pstmt.setString(3, user.getRole());
                pstmt.addBatch();
            }
            pstmt.executeBatch();

            // Also save student-specific data (scores + action plans)
            for (User user : users.values()) {
                if (user instanceof Student) {
                    Student s = (Student) user;
                    saveStudentScores(s);
                    saveActionPlan(s);
                }
            }
            System.out.println("User data saved to SQLite.");
        } catch (SQLException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static Map<String, User> loadUsers() {
        Map<String, User> users = new HashMap<>();
        String sql = "SELECT username, password, role FROM users";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String username = rs.getString("username");
                String password = rs.getString("password");
                String role = rs.getString("role");

                User user;
                if (role.equals("TEACHER")) {
                    user = new Teacher(username, password, "General");
                } else {
                    user = new Student(username, password);
                }

                // Load joined classrooms for this user
                loadJoinedClassrooms(user);

                users.put(username, user);
            }

            // Load student-specific data
            for (User user : users.values()) {
                if (user instanceof Student) {
                    Student s = (Student) user;
                    loadStudentScores(s);
                    loadActionPlan(s);
                }
            }

            System.out.println("User data loaded from SQLite.");
        } catch (SQLException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }

    // ==================== STUDENT SCORES ====================

    private static void saveStudentScores(Student student) throws SQLException {
        String sql = "INSERT OR REPLACE INTO student_scores (student_username, subtopic, score) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Map.Entry<String, Integer> entry : student.getTopicScores().entrySet()) {
                pstmt.setString(1, student.getUsername());
                pstmt.setString(2, entry.getKey());
                pstmt.setInt(3, entry.getValue());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }

    private static void loadStudentScores(Student student) throws SQLException {
        String sql = "SELECT subtopic, score FROM student_scores WHERE student_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getUsername());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                student.updateScore(rs.getString("subtopic"), rs.getInt("score"));
            }
        }
    }

    // ==================== ACTION PLANS ====================

    private static void saveActionPlan(Student student) throws SQLException {
        if (student.getActionPlan() == null || student.getActionPlan().isEmpty()) return;

        // Clear old plan first, then insert fresh
        String deleteSql = "DELETE FROM action_plans WHERE student_username = ?";
        String insertSql = "INSERT INTO action_plans (student_username, topic, description, status, is_completed) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement delStmt = conn.prepareStatement(deleteSql)) {
                delStmt.setString(1, student.getUsername());
                delStmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                for (RecommendationItem item : student.getActionPlan()) {
                    pstmt.setString(1, student.getUsername());
                    pstmt.setString(2, item.getTopic());
                    pstmt.setString(3, item.getDescription());
                    pstmt.setString(4, item.getStatus());
                    pstmt.setInt(5, item.isCompleted() ? 1 : 0);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }
        }
    }

    private static void loadActionPlan(Student student) throws SQLException {
        String sql = "SELECT topic, description, status, is_completed FROM action_plans WHERE student_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getUsername());
            ResultSet rs = pstmt.executeQuery();
            List<RecommendationItem> plan = new ArrayList<>();
            while (rs.next()) {
                plan.add(new RecommendationItem(
                    rs.getString("topic"),
                    rs.getString("description"),
                    rs.getInt("is_completed") == 1,
                    rs.getString("status")
                ));
            }
            if (!plan.isEmpty()) {
                student.setActionPlan(plan);
            }
        }
    }

    // ==================== JOINED CLASSROOMS ====================

    private static void loadJoinedClassrooms(User user) throws SQLException {
        String sql;
        if (user.getRole().equals("TEACHER")) {
            sql = "SELECT classroom_id FROM classrooms WHERE teacher_username = ?";
        } else {
            sql = "SELECT classroom_id FROM enrollments WHERE student_username = ?";
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUsername());
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                user.joinClassroom(rs.getString("classroom_id"));
            }
        }
    }

    // ==================== CLASSROOM OPERATIONS ====================

    public static void saveClassrooms(Map<String, Classroom> classrooms) {
        String classroomSql = "INSERT OR REPLACE INTO classrooms (classroom_id, password, teacher_username) VALUES (?, ?, ?)";
        String enrollSql = "INSERT OR IGNORE INTO enrollments (classroom_id, student_username) VALUES (?, ?)";
        String questionSql = "INSERT OR REPLACE INTO questions (classroom_id, subject, topic, subtopic, difficulty, question_text, opt1, opt2, opt3, opt4, correct_answer) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Save classrooms
            try (PreparedStatement pstmt = conn.prepareStatement(classroomSql)) {
                for (Classroom c : classrooms.values()) {
                    pstmt.setString(1, c.getClassroomId());
                    pstmt.setString(2, c.getPassword());
                    pstmt.setString(3, c.getTeacherUsername());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            // Save enrollments
            try (PreparedStatement pstmt = conn.prepareStatement(enrollSql)) {
                for (Classroom c : classrooms.values()) {
                    for (String student : c.getStudentUsernames()) {
                        pstmt.setString(1, c.getClassroomId());
                        pstmt.setString(2, student);
                        pstmt.addBatch();
                    }
                }
                pstmt.executeBatch();
            }

            // Save questions (clear old ones first for each classroom)
            for (Classroom c : classrooms.values()) {
                try (PreparedStatement delStmt = conn.prepareStatement("DELETE FROM questions WHERE classroom_id = ?")) {
                    delStmt.setString(1, c.getClassroomId());
                    delStmt.executeUpdate();
                }
                try (PreparedStatement pstmt = conn.prepareStatement(questionSql)) {
                    for (List<Question> qList : c.getQuestionBank().values()) {
                        for (Question q : qList) {
                            MCQQuestion mcq = (MCQQuestion) q;
                            pstmt.setString(1, c.getClassroomId());
                            pstmt.setString(2, mcq.getSubject());
                            pstmt.setString(3, mcq.getTopic());
                            pstmt.setString(4, mcq.getSubTopic());
                            pstmt.setInt(5, mcq.getDifficulty());
                            pstmt.setString(6, mcq.getQuestionText());
                            List<String> opts = mcq.getOptions();
                            pstmt.setString(7, opts.get(0));
                            pstmt.setString(8, opts.get(1));
                            pstmt.setString(9, opts.get(2));
                            pstmt.setString(10, opts.get(3));
                            pstmt.setString(11, mcq.getCorrectAnswer());
                            pstmt.addBatch();
                        }
                    }
                    pstmt.executeBatch();
                }
            }
            System.out.println("Classroom data saved to SQLite.");
        } catch (SQLException e) {
            System.err.println("Error saving classrooms: " + e.getMessage());
        }
    }

    public static Map<String, Classroom> loadClassrooms() {
        Map<String, Classroom> classrooms = new HashMap<>();

        // 1. Load classroom records
        String sql = "SELECT classroom_id, password, teacher_username FROM classrooms";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Classroom c = new Classroom(
                    rs.getString("classroom_id"),
                    rs.getString("password"),
                    rs.getString("teacher_username")
                );
                classrooms.put(c.getClassroomId(), c);
            }
        } catch (SQLException e) {
            System.err.println("Error loading classrooms: " + e.getMessage());
        }

        // 2. Load enrollments
        String enrollSql = "SELECT classroom_id, student_username FROM enrollments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(enrollSql)) {
            while (rs.next()) {
                Classroom c = classrooms.get(rs.getString("classroom_id"));
                if (c != null) {
                    c.addStudent(rs.getString("student_username"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading enrollments: " + e.getMessage());
        }

        // 3. Load questions into each classroom
        String qSql = "SELECT classroom_id, subject, topic, subtopic, difficulty, question_text, opt1, opt2, opt3, opt4, correct_answer FROM questions";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(qSql)) {
            while (rs.next()) {
                Classroom c = classrooms.get(rs.getString("classroom_id"));
                if (c != null) {
                    MCQQuestion q = new MCQQuestion(
                        rs.getString("subject"),
                        rs.getString("topic"),
                        rs.getString("subtopic"),
                        rs.getInt("difficulty"),
                        rs.getString("question_text"),
                        Arrays.asList(rs.getString("opt1"), rs.getString("opt2"), rs.getString("opt3"), rs.getString("opt4")),
                        rs.getString("correct_answer")
                    );
                    c.addQuestion(q);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading questions: " + e.getMessage());
        }

        return classrooms;
    }
}