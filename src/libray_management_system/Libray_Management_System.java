package libray_management_system;

import com.formdev.flatlaf.FlatLightLaf; 
import javax.swing.UIManager;
import view.MainForm;

public class Libray_Management_System {
    public static void main(String[] args) {
        try {
           
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

      
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainForm().setVisible(true);
            }
        });
    }
}