import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

@SuppressWarnings("serial")
public class ClosetPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JFrame parent;
    private final Closet closet;
    private final JPanel itemsPanel;
    private final JLabel countLabel;
    private String currentCategory = "전체";

    public ClosetPanel(JFrame parent, Closet closet) {
        this.parent = parent;
        this.closet = closet;

        setLayout(new BorderLayout(5, 5));
        UITheme.styleSectionPanel(this, "내 옷장");

        countLabel = new JLabel("전체 · 0개");
        countLabel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel guideLabel = new JLabel("옷장 카드를 클릭하면 삭제됩니다.");
        guideLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(UITheme.CARD);
        topHeader.add(countLabel, BorderLayout.WEST);
        topHeader.add(guideLabel, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout(5, 5));
        header.setBackground(UITheme.CARD);
        header.add(topHeader, BorderLayout.NORTH);
        header.add(createFilterButtons(), BorderLayout.CENTER);

        itemsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        itemsPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        itemsPanel.setBackground(UITheme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setPreferredSize(new Dimension(600, 620));
        scrollPane.setMinimumSize(new Dimension(360, 320));
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);

        add(header, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        refresh();
    }

    private JPanel createFilterButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        panel.setBackground(UITheme.CARD);
        for (String category : new String[]{"전체", ClothingConstants.CATEGORY_TOP, ClothingConstants.CATEGORY_BOTTOM, ClothingConstants.CATEGORY_SHOES, ClothingConstants.CATEGORY_HAT}) {
            JButton button = new JButton(category);
            UITheme.styleFilterButton(button);
            button.addActionListener(e -> showCategory(category));
            panel.add(button);
        }
        return panel;
    }

    public void showCategory(String category) {
        currentCategory = category;
        refresh();
    }

    public void refresh() {
        itemsPanel.removeAll();
        ArrayList<ClothingItem> allItems = closet.getAllItems();
        int visibleCount = 0;

        for (ClothingItem item : allItems) {
            if (!"전체".equals(currentCategory)
                    && !currentCategory.equals(item.getCategory())) {
                continue;
            }
            JButton button = ClothingCardFactory.createItemButton(item, 180);
            button.setToolTipText("클릭하면 내 옷장에서 삭제됩니다.");
            button.addActionListener(e -> removeItem(item));
            itemsPanel.add(button);
            visibleCount++;
        }

        countLabel.setText(currentCategory + " · " + visibleCount
                + "개 / 전체 " + allItems.size() + "개");
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    private void removeItem(ClothingItem item) {
        if (MessageUtil.confirm(
                parent,
                item.getName() + "을(를) 내 옷장에서 삭제하시겠습니까?",
                "옷 삭제")) {
            closet.removeItem(item);
            refresh();
        }
    }
}
