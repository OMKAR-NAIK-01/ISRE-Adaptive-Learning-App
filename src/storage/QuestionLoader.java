package storage;

import model.MCQQuestion;
import model.Question;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuestionLoader {

    // Path to our new external database
    private static final String FILE_PATH = "data/questions.csv";

    /**
     * Reads the CSV file and groups questions by their Subject/Topic.
     * 
     * @return A Map where the key is the Subject (e.g., "Java OOP") and the value
     *         is a list of Questions.
     */
    public static Map<String, List<Question>> loadQuestionsBySubject() {
        Map<String, List<Question>> subjectMap = new HashMap<>();

        // Using try-with-resources to automatically close the file reader
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                
                // Now expecting 10 columns of data!
                if (parts.length == 10) {
                    String subject = parts[0].trim();
                    String topic = parts[1].trim();
                    String subTopic = parts[2].trim();
                    int difficulty = Integer.parseInt(parts[3].trim()); // Convert String to Int
                    String questionText = parts[4].trim();
                    List<String> options = Arrays.asList(parts[5].trim(), parts[6].trim(), parts[7].trim(), parts[8].trim());
                    String correctAnswer = parts[9].trim();

                    MCQQuestion question = new MCQQuestion(subject, topic, subTopic, difficulty, questionText, options, correctAnswer);

                    // Grouping by Subject for the top-level map
                    subjectMap.putIfAbsent(subject, new ArrayList<>());
                    subjectMap.get(subject).add(question);
                }
            }
            System.out.println("Question bank loaded successfully!");

        } catch (IOException e) {
            System.err.println("Error loading question bank: " + e.getMessage());
        }

        return subjectMap;
    }

    /**
     * Appends a new question line to the CSV file without overwriting existing data.
     */
    public static boolean addQuestionToBank(String csvLine) {
        // The 'true' parameter in FileWriter turns on "Append Mode"
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            bw.newLine(); // Move to a new line
            bw.write(csvLine);
            return true;
        } catch (IOException e) {
            System.err.println("Error adding question to file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Parses a custom CSV file uploaded by a Teacher.
     */
    public static List<Question> loadBulkQuestions(java.io.File file) {
        List<Question> newQuestions = new ArrayList<>();

        try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
            String line;
            // Note: We DO NOT skip the first line because our previous CSV design didn't use headers. 
            // If your new CSVs have headers, uncomment the next line:
            // br.readLine(); 

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                
                // Validate data length!
                if (parts.length == 10) {
                    String subject = parts[0].trim();
                    String topic = parts[1].trim();
                    String subTopic = parts[2].trim();
                    int difficulty = Integer.parseInt(parts[3].trim());
                    String questionText = parts[4].trim();
                    List<String> options = java.util.Arrays.asList(parts[5].trim(), parts[6].trim(), parts[7].trim(), parts[8].trim());
                    String correctAnswer = parts[9].trim();

                    newQuestions.add(new MCQQuestion(subject, topic, subTopic, difficulty, questionText, options, correctAnswer));
                }
            }
        } catch (java.io.IOException | NumberFormatException e) {
            System.err.println("Error parsing bulk upload: " + e.getMessage());
        }

        return newQuestions;
    }
}