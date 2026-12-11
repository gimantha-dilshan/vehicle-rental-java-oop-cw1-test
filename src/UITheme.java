import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/** Shared visual styling for the vehicle rental application. */
public final class UITheme {

    public static final Color NAVY = new Color(24, 42, 69);
    public static final Color BLUE = new Color(42, 105, 179);
    public static final Color GREEN = new Color(35, 139, 105);
    public static final Color RED = new Color(184, 71, 79);
    public static final Color BACKGROUND = new Color(243, 246, 250);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(48, 60, 75);
    public static final Color MUTED = new Color(112, 124, 139);
    private static final Color BORDER = new Color(215, 223, 232);

    private UITheme() {
    }

    public static void styleInput(JComponent component) {
        component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        component.setForeground(TEXT);
        component.setBackground(WHITE);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 9, 6, 9)));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setForeground(TEXT);
        comboBox.setBackground(WHITE);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER));
        comboBox.setFocusable(false);
    }

    public static void styleButton(JButton button, Color background) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(WHITE);
        button.setBackground(background);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setMargin(new Insets(8, 14, 8, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setSelectionBackground(new Color(220, 235, 250));
        table.setSelectionForeground(NAVY);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(232, 237, 243));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setBackground(new Color(232, 238, 245));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable source, Object value, boolean selected, boolean focused,
                    int row, int column) {
                java.awt.Component component = super.getTableCellRendererComponent(
                        source, value, selected, focused, row, column);
                if (!selected) {
                    component.setBackground(row % 2 == 0 ? WHITE : new Color(248, 250, 252));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return component;
            }
        });
    }
}