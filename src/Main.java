import gui.LoginFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import logic.EmployeeManager;
import logic.FileHandler;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Use Swing's default look and feel if the system one is unavailable.
            }

            FileHandler fileHandler = new FileHandler(
                    "data/employees.csv",
                    "data/departments.csv"
            );
            EmployeeManager manager = new EmployeeManager(fileHandler);

            // Warn immediately if duplicate IDs were found and removed
            if (!manager.getDuplicateReports().isEmpty()) {
                JOptionPane.showMessageDialog(null,
                        "Duplicate Employee IDs were found in the data file!\n"
                        + "The duplicates were removed (the first entry of each ID was kept).\n"
                        + "Please review and fix the data file immediately.\n\n"
                        + String.join("\n", manager.getDuplicateReports()),
                        "Duplicate IDs Detected", JOptionPane.ERROR_MESSAGE);
            }

            new LoginFrame(manager).setVisible(true);
        });
    }
}