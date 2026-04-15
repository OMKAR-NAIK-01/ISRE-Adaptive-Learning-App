# Intelligent Study Recommendation Engine (ISRE) 📚🤖

A fully adaptive, desktop-based Learning Management System designed to bridge the gap between static testing and intelligent, dynamic study paths. Built with Java and powered by an embedded SQLite database, the ISRE provides a seamless and modern ecosystem for both educators and students.

## 🚀 Features

### For Students
- **Adaptive Quiz Engine**: The quiz algorithm dynamically adjusts the difficulty level of incoming questions in real-time based on your consecutive correct or incorrect answers.
- **Intelligent 3-Tier Action Plan**: After a quiz, the engine generates an actionable feedback loop classifying topics as **❗ Weak**, **⚠ Moderate**, or **✅ Strong**.
- **Study Synchronization**: Self-study checklists allow students to manually mark off weak topics they reviewed, instantly updating their progress in the analytics ecosystem.
- **Glassmorphic UI**: Enjoy a stunning, modern, clean-light aesthetic featuring sleek animations, translucent cards, and an intuitive modern sidebar layout.

### For Teachers
- **Command Dashboard**: Manage multiple classrooms and track structural student progress effortlessly.
- **Advanced Performance Analytics**: A real-time, searchable, and sortable Dashboard built with Java 8 Streams to instantly filter student data, track raw scores, and review their actionable statuses natively.
- **Bulk Content Upload**: Automatically populate your Question Banks by parsing and injecting questions from external `.csv` blueprints straight into the active memory repository.

## 🛠️ Technology Stack
- **Core Architecture**: Java (JDK 8+) Object-Oriented paradigm.
- **Graphical Interface**: Java Swing integrated closely with `FlatLaf` (Flat Light Look and Feel) for a highly polished, OS-agnostic UI.
- **Database Layer**: Embedded SQLite via JDBC handling schema-less persistence seamlessly.

## 📦 Installation & Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/OMKAR-NAIK-01/ISRE-Adaptive-Learning-App.git
   cd ISRE-Adaptive-Learning-App
   ```

2. **System Requirements**
   - Ensure you have **Java Development Kit (JDK)** installed on your machine.
   - Configure your environment variables so the `java` and `javac` commands operate globally in your terminal.

3. **Running the Application (Windows)**
   Simply execute the provided batch script to auto-compile and launch the system:
   ```cmd
   .\run.bat
   ```

## 📸 Previews

*(Recommendation: Drag and drop screenshots of your Teacher Analytics, Student Dashboard, and Adaptive Quiz interfaces here!)*

## 🤝 Contributing
Contributions, issues, and feature requests are always welcome! 

## 📄 License
This project is completely open-source and available for educational utilization.
