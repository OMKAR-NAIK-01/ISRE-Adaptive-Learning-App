package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Classroom implements Serializable {
    private String classroomId;      // e.g., "Java_Section_C"
    private String password;         // For joining
    
    // We store usernames to link to the main User database without duplicating data
    private List<String> teacherUsernames; 
    private List<String> studentUsernames;
    
    // The localized Question Bank! (Subject/Topic as Key)
    private Map<String, List<Question>> questionBank;

    public Classroom(String classroomId, String password, String creatorUsername) {
        this.classroomId = classroomId;
        this.password = password;
        
        this.teacherUsernames = new ArrayList<>();
        this.teacherUsernames.add(creatorUsername); // The creator is the first teacher
        
        this.studentUsernames = new ArrayList<>();
        this.questionBank = new HashMap<>();
    }

    // --- Getters & Core Logic ---
    public String getClassroomId() { return classroomId; }
    public String getPassword() { return password; }
    public String getTeacherUsername() { return teacherUsernames.get(0); }
    public List<String> getStudentUsernames() { return studentUsernames; }
    public Map<String, List<Question>> getQuestionBank() { return questionBank; }

    public boolean authenticate(String attemptPassword) {
        return this.password.equals(attemptPassword);
    }

    public void addStudent(String username) {
        if (!studentUsernames.contains(username)) {
            studentUsernames.add(username);
        }
    }

    public void addTeacher(String username) {
        if (!teacherUsernames.contains(username)) {
            teacherUsernames.add(username);
        }
    }

    // Adds a question to this specific classroom's bank
    public void addQuestion(Question q) {
        // Group by Subject for easy retrieval later
        questionBank.putIfAbsent(q.getSubject(), new ArrayList<>());
        questionBank.get(q.getSubject()).add(q);
    }

    public void addQuestions(List<Question> newQuestions) {
        for (Question q : newQuestions) {
            this.addQuestion(q); // Reuses your existing safe insert logic!
        }
    }
}
