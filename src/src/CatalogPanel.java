import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.function.Consumer;

@SuppressWarnings("serial")
public class CatalogPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Catalog catalog;
    private final Consumer<ClothingItem> addToClosetHandler;
    private final Consumer<ClothingItem> deleteCustomHandler;
    private final Runnable addCustomHandler;

    private final JPanel itemsPanel;
    private final JLabel titleLabel;
    private String currentCategory = "전체";

    public CatalogPanel(
            Catalog catalog,
            Consumer<ClothingItem> addToClosetHandler,
            Consumer<ClothingItem> deleteCustomHandler,
            Runnable addCustomHandler) {
        this.catalog = catalog;
        this.addToClosetHandler = addToClosetHandler;
        this.deleteCustomHandler = deleteCustomHandler;
        this.addCustomHandler = addCustomHandler;

        setLayout(new BorderLayout(8, 8));
        UITheme.styleSectionPanel(this, "옷 카탈로그");

        titleLabel = new JLabel("전체 옷 목록");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 14));
        titleLabel.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel headerPanel = new JPanel(new BorderLayout(5, 5));
        headerPanel.setBackground(UITheme.CARD);
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(createFilterButtons(), BorderLayout.CENTER);

        itemsPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        itemsPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        itemsPanel.setBackground(UITheme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scrollPane.getViewport().setBackground(UITheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        showCategory("전체");
    }

    private JPanel createFilterButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 5));
        panel.setBackground(UITheme.CARD);

        for (String category : new String[]{"전체", ClothingConstants.CATEGORY_TOP, ClothingConstants.CATEGORY_BOTTOM, ClothingConstants.CATEGORY_SHOES, ClothingConstants.CATEGORY_HAT}) {
            JButton button = new JButton(category);
            UITheme.styleFilterButton(button);
            button.addActionListener(e -> showCategory(category));
            panel.add(button);
        }

        panel.add(Box.createHorizontalStrut(12));
        JButton addButton = new JButton("+ 내 옷 직접 추가");
        UITheme.stylePrimaryButton(addButton);
        addButton.addActionListener(e -> addCustomHandler.run());
        panel.add(addButton);
        return panel;
    }

    public void showCategory(String category) {
        currentCategory = category;
        refresh();
    }

    public void refresh() {
        itemsPanel.removeAll();
        ArrayList<ClothingItem> items = catalog.getItems();
        int displayedCount = 0;

        for (ClothingItem item : items) {
            if (!"전체".equals(currentCategory)
                    && !currentCategory.equals(item.getCategory())) {
                continue;
            }
            itemsPanel.add(createCatalogCard(item));
            displayedCount++;
        }

        titleLabel.setText(("전체".equals(currentCategory)
                ? "전체 옷 목록"
                : currentCategory + " 목록") + " - " + displayedCount + "개");
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }

    public String getCurrentCategory() {
        return currentCategory;
    }

    private JPanel createCatalogCard(ClothingItem item) {
        JPanel card = new JPanel(new BorderLayout(7, 7));
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(6, 6, 6, 6)));

        JButton itemButton = ClothingCardFactory.createItemButton(item, 180);
        itemButton.setToolTipText("클릭하면 내 옷장에 추가됩니다.");
        itemButton.addActionListener(e -> addToClosetHandler.accept(item));
        card.add(itemButton, BorderLayout.CENTER);

        if (item.isCustomItem()) {
            JButton deleteButton = new JButton("직접 등록 옷 삭제");
            UITheme.styleDangerButton(deleteButton);
            deleteButton.setToolTipText("직접 등록한 옷을 카탈로그에서 완전히 삭제합니다.");
            deleteButton.addActionListener(e -> deleteCustomHandler.accept(item));
            card.add(deleteButton, BorderLayout.SOUTH);
        }
        return card;
    }
}
