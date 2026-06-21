import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public final class UITheme {
    public static final Color NAVY = new Color(30, 50, 82);
    public static final Color BLUE = new Color(47, 111, 237);
    public static final Color BLUE_DARK = new Color(32, 82, 190);
    public static final Color BACKGROUND = new Color(243, 246, 250);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(218, 224, 232);
    public static final Color TEXT = new Color(38, 45, 56);
    public static final Color MUTED = new Color(105, 115, 130);
    public static final Color DANGER = new Color(210, 68, 68);

    public static final Font NORMAL_FONT = new Font("맑은 고딕", Font.PLAIN, 13);
    public static final Font BOLD_FONT = new Font("맑은 고딕", Font.BOLD, 13);

    private UITheme() {
    }

    public static void applyGlobalStyle() {
        UIManager.put("Label.font", NORMAL_FONT);
        UIManager.put("Button.font", BOLD_FONT);
        UIManager.put("TextField.font", NORMAL_FONT);
        UIManager.put("ComboBox.font", NORMAL_FONT);
        UIManager.put("OptionPane.messageFont", NORMAL_FONT);
        UIManager.put("OptionPane.buttonFont", BOLD_FONT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("Viewport.background", BACKGROUND);
    }

    public static void styleSectionPanel(JPanel panel, String title) {
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                BorderFactory.createEmptyBorder(),
                                title,
                                0,
                                0,
                                new Font("맑은 고딕", Font.BOLD, 16),
                                NAVY),
                        new EmptyBorder(12, 12, 12, 12))));
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(BOLD_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BLUE_DARK),
                new EmptyBorder(9, 16, 9, 16)));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(BOLD_FONT);
        button.setForeground(NAVY);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(8, 14, 8, 14)));
    }

    public static void styleFilterButton(JButton button) {
        button.setFont(BOLD_FONT);
        button.setForeground(NAVY);
        button.setBackground(new Color(238, 243, 251));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 12, 7, 12)));
    }

    public static void styleDangerButton(JButton button) {
        button.setFont(BOLD_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(DANGER);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DANGER.darker()),
                new EmptyBorder(7, 12, 7, 12)));
    }

    public static void styleInput(JComponent component) {
        component.setFont(NORMAL_FONT);
        component.setBackground(Color.WHITE);
        component.setForeground(TEXT);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(6, 8, 6, 8)));
    }
}
