import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public final class ClothingCardFactory {
    private ClothingCardFactory() {
    }

    public static JButton createItemButton(ClothingItem item, int imageSize) {
        ImageIcon imageIcon = ImageManager.loadScaledImage(
                item.getImagePath(), imageSize, imageSize);

        String buttonText = "<html><div style='text-align:center;'>"
                + "<b>" + safeText(item.getName()) + "</b><br>"
                + safeText(item.getCategory()) + " / " + safeText(item.getColor()) + "<br>"
                + "두께: " + safeText(item.getThickness()) + "<br>"
                + "계절: " + safeText(item.getSeasons()) + "<br>"
                + "소재: " + safeText(item.getMaterial()) + "<br>"
                + "핏: " + safeText(item.getFit()) + "<br>"
                + "스타일: " + safeText(item.getStyle())
                + (item.isWaterproof() ? "<br>생활 방수 가능" : "")
                + "</div></html>";

        JButton button = new JButton(buttonText, imageIcon);
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setVerticalAlignment(SwingConstants.CENTER);
        button.setIconTextGap(8);
        button.setBackground(UITheme.CARD);
        button.setForeground(UITheme.TEXT);
        button.setFont(UITheme.NORMAL_FONT);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(8, 8, 8, 8)));
        return button;
    }

    private static String safeText(String value) {
        if (value == null || value.isBlank()) {
            return "정보 없음";
        }
        return value;
    }
}
