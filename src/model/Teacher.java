package model;

// Inheritance: Teacher inherits from User, just like Student does!
public class Teacher extends User {

    private String department;

    public Teacher(String username, String password, String department) {
        super(username, password, "TEACHER"); // <-- Added the third parameter here!
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }
}