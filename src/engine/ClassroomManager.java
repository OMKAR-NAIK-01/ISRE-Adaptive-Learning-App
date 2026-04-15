package engine;

import model.Classroom;
import model.User;
import storage.DataHandler;

import java.util.Map;

public class ClassroomManager {
    private Map<String, Classroom> globalClassrooms;

    public ClassroomManager() {
        // Load all classrooms from the hard drive when the app starts
        globalClassrooms = DataHandler.loadClassrooms();
    }

    public Map<String, Classroom> getAllClassrooms() {
        return globalClassrooms;
    }

    public Classroom getClassroom(String classroomId) {
        return globalClassrooms.get(classroomId);
    }

    // Teacher Flow: Create a new classroom
    public boolean createClassroom(String classroomId, String password, User teacher) {
        if (globalClassrooms.containsKey(classroomId)) {
            return false; // Classroom ID already exists!
        }
        
        Classroom newClass = new Classroom(classroomId, password, teacher.getUsername());
        globalClassrooms.put(classroomId, newClass);
        teacher.joinClassroom(classroomId);
        
        saveData();
        return true;
    }

    // Student/Teacher Flow: Join an existing classroom
    public boolean joinClassroom(String classroomId, String password, User user) {
        Classroom c = globalClassrooms.get(classroomId);
        
        if (c != null && c.authenticate(password)) {
            user.joinClassroom(classroomId);
            
            if (user.getRole().equals("STUDENT")) {
                c.addStudent(user.getUsername());
            } else {
                c.addTeacher(user.getUsername());
            }
            
            saveData();
            return true;
        }
        return false; // Wrong ID or Password
    }

    // Save changes to the hard drive
    public void saveData() {
        DataHandler.saveClassrooms(globalClassrooms);
    }
}
