package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class User implements Serializable {
    private String username;
    private String password;
    private String role;
    private List<String> joinedClassrooms; // NEW: Tracks their classrooms

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.joinedClassrooms = new ArrayList<>(); // Initialize the list!
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public List<String> getJoinedClassrooms() { return joinedClassrooms; }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    public void joinClassroom(String classroomId) {
        if (!joinedClassrooms.contains(classroomId)) {
            joinedClassrooms.add(classroomId);
        }
    }
}