package storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // This will create a file named 'isre.db' in your project root
    private static final String DB_URL = "jdbc:sqlite:isre.db"; 

    // Explicitly load the SQLite driver so Java knows how to talk to it
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC Driver not found! Add sqlite-jdbc.jar to classpath.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        // SQL strings to build our multi-tenant architecture
        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "username TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL, " +
                "role TEXT NOT NULL)";

        String createClassroomsTable = "CREATE TABLE IF NOT EXISTS classrooms (" +
                "classroom_id TEXT PRIMARY KEY, " +
                "password TEXT NOT NULL, " +
                "teacher_username TEXT NOT NULL, " +
                "FOREIGN KEY (teacher_username) REFERENCES users(username))";

        String createEnrollmentsTable = "CREATE TABLE IF NOT EXISTS enrollments (" +
                "classroom_id TEXT NOT NULL, " +
                "student_username TEXT NOT NULL, " +
                "PRIMARY KEY (classroom_id, student_username), " +
                "FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id), " +
                "FOREIGN KEY (student_username) REFERENCES users(username))";

        String createQuestionsTable = "CREATE TABLE IF NOT EXISTS questions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "classroom_id TEXT NOT NULL, " +
                "subject TEXT NOT NULL, " +
                "topic TEXT NOT NULL, " +
                "subtopic TEXT NOT NULL, " +
                "difficulty INTEGER NOT NULL, " +
                "question_text TEXT NOT NULL, " +
                "opt1 TEXT NOT NULL, opt2 TEXT NOT NULL, opt3 TEXT NOT NULL, opt4 TEXT NOT NULL, " +
                "correct_answer TEXT NOT NULL, " +
                "FOREIGN KEY (classroom_id) REFERENCES classrooms(classroom_id))";

        String createScoresTable = "CREATE TABLE IF NOT EXISTS student_scores (" +
                "student_username TEXT NOT NULL, " +
                "subtopic TEXT NOT NULL, " +
                "score INTEGER NOT NULL, " +
                "PRIMARY KEY (student_username, subtopic), " +
                "FOREIGN KEY (student_username) REFERENCES users(username))";

        String createActionPlanTable = "CREATE TABLE IF NOT EXISTS action_plans (" +
                "student_username TEXT NOT NULL, " +
                "topic TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "status TEXT NOT NULL, " +
                "is_completed INTEGER DEFAULT 0, " +
                "PRIMARY KEY (student_username, topic), " +
                "FOREIGN KEY (student_username) REFERENCES users(username))";

        // Execute the table creation
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createUsersTable);
            stmt.execute(createClassroomsTable);
            stmt.execute(createEnrollmentsTable);
            stmt.execute(createQuestionsTable);
            stmt.execute(createScoresTable);
            stmt.execute(createActionPlanTable);
            
            System.out.println("SQLite Database Initialized Successfully.");
            
        } catch (SQLException e) {
            System.err.println("Database Initialization Failed: " + e.getMessage());
        }
    }
}
