import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // Keep the platform default look and feel if Nimbus is unavailable.
        }

        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LoginForm login = new LoginForm();
                login.setVisible(true);
            }
        });
    }
}
