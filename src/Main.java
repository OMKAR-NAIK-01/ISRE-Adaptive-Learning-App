import ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import com.formdev.flatlaf.FlatLightLaf;

public class Main {
    public static void main(String[] args) {
        // Initialize the SQLite Database!
        storage.DatabaseConnection.initializeDatabase();

        // 2. Apply the Modern UI Theme (FlatLaf)
        try {
            // SWITCH TO LIGHT MODE (Clean Light Theme)
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf()); 
            
            // --- CLEAN LIGHT COLOR PALETTE ---
            UIManager.put("Component.accentColor", new java.awt.Color(99, 102, 241)); // Indigo 
            UIManager.put("Component.focusColor", new java.awt.Color(99, 102, 241));
            UIManager.put("TextComponent.caretColor", new java.awt.Color(0, 0, 0));
            
            // Sleek structural styling
            UIManager.put("Button.arc", 12); 
            UIManager.put("Component.arc", 8);  
            UIManager.put("TextComponent.arc", 8);
            
        } catch (Exception ex) {
            System.err.println("Failed to initialize modern theme.");
        }

        // Swing UI should always be started on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame app = new MainFrame();
            app.setVisible(true);
        });
    }
}