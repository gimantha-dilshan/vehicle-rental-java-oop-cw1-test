import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                RentalManager manager = new RentalManager();
                RentalGUI gui = new RentalGUI(manager);
                gui.setVisible(true);
            }
        });
    }
}
