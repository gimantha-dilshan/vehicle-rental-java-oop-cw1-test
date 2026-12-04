import com.vehiclerental.exception.RentalException;
import com.vehiclerental.persistence.FileDataRepository;
import com.vehiclerental.service.RentalService;
import com.vehiclerental.ui.MainFrame;
import com.vehiclerental.ui.UiTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

/**
 * Application entry point for the Vehicle Rental Management System.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            installLookAndFeel();
            RentalService service = new RentalService(
                    new FileDataRepository(Path.of("data", "rental_system.dat"))
            );
            try {
                service.initialize();
            } catch (RentalException ex) {
                UiTheme.showError(null, "Startup error: " + ex.getMessage());
            }
            MainFrame frame = new MainFrame(service);
            frame.setVisible(true);
        });
    }

    private static void installLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back to default Swing Look & Feel.
        }
    }
}
