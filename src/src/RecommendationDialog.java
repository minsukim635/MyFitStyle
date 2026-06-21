import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * TOP 3 코디 추천 결과를 표시하고 코디별 피드백을 처리하는 다이얼로그.
 * MainGUI에서 추천 결과 UI 책임을 분리하기 위해 별도 클래스로 구성했다.
 */
@SuppressWarnings("serial")
public class RecommendationDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private final RecommendationEngine recommendationEngine;
    private final UserPreferenceManager userPreferenceManager;
    private final Closet closet;
    private final UserProfile userProfile;
    private final RegionInfo region;
    private final KmaWeatherInfo weather;
    private List<OutfitRecommendation> outfits;

    private JPanel rankingsPanel;

    public RecommendationDialog(
            JFrame owner,
            RecommendationEngine recommendationEngine,
            UserPreferenceManager userPreferenceManager,
            Closet closet,
            UserProfile userProfile,
            RegionInfo region,
            KmaWeatherInfo weather,
            List<OutfitRecommendation> outfits) {

        super(owner, "기상청 날씨 기반 추천 코디 TOP 3", true);
        this.recommendationEngine = recommendationEngine;
        this.userPreferenceManager = userPreferenceManager;
        this.closet = closet;
        this.userProfile = userProfile;
        this.region = region;
        this.weather = weather;
        this.outfits = outfits;

        initializeDialog();
    }

    public void showDialog() {
        setVisible(true);
    }

    private void initializeDialog() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(18, 18, 18, 18));
        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.add(createWeatherPanel(), BorderLayout.NORTH);
        mainPanel.add(createRankingsScrollPane(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
        AppWindowManager.applyDialogSize(this, 1180, 850);
    }

    private JComponent createWeatherPanel() {
        String weatherText = "<html><div style='text-align:center;'>"
                + "<b>" + region.getRegionName() + "</b>"
                + " &nbsp; | &nbsp; 기온 " + weather.getTemperature() + "°C"
                + " &nbsp; | &nbsp; 습도 " + weather.getHumidity() + "%"
                + " &nbsp; | &nbsp; " + weather.getWeatherDescription()
                + " &nbsp; | &nbsp; 풍속 " + weather.getWindSpeed() + "m/s"
                + "</div></html>";

        JLabel weatherLabel = new JLabel(weatherText, SwingConstants.CENTER);
        weatherLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        weatherLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(12, 10, 12, 10)));
        weatherLabel.setOpaque(true);
        weatherLabel.setBackground(UITheme.CARD);
        weatherLabel.setForeground(UITheme.TEXT);
        return weatherLabel;
    }

    private JScrollPane createRankingsScrollPane() {
        rankingsPanel = new JPanel();
        rankingsPanel.setLayout(new BoxLayout(rankingsPanel, BoxLayout.Y_AXIS));
        rankingsPanel.setBackground(UITheme.BACKGROUND);
        refreshRankingsPanel();

        JScrollPane scrollPane = new JScrollPane(rankingsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        return scrollPane;
    }

    private JPanel createButtonPanel() {
        JButton retryButton = new JButton("새로운 TOP 3 다시 추천");
        JButton closeButton = new JButton("닫기");
        UITheme.stylePrimaryButton(retryButton);
        UITheme.styleSecondaryButton(closeButton);

        retryButton.addActionListener(e -> reloadRecommendations());
        closeButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UITheme.BACKGROUND);
        buttonPanel.add(retryButton);
        buttonPanel.add(closeButton);
        return buttonPanel;
    }

    private void reloadRecommendations() {
        List<OutfitRecommendation> nextOutfits = recommendationEngine.recommendTop3(
                closet,
                userProfile,
                weather.getTemperature());

        if (nextOutfits == null || nextOutfits.isEmpty()
                || !nextOutfits.get(0).isComplete()) {
            MessageUtil.warning(
                    this,
                    "추천에 필요한 옷이 부족합니다.\n상의, 하의, 신발을 각각 추가해주세요.",
                    "추천 불가");
            return;
        }

        outfits = nextOutfits;
        refreshRankingsPanel();
    }

    private void refreshRankingsPanel() {
        rankingsPanel.removeAll();
        List<Integer> displayedSuitabilities =
                RecommendationScoreNormalizer.toRankedSuitabilities(outfits);

        for (int i = 0; i < outfits.size(); i++) {
            rankingsPanel.add(createRankedOutfitPanel(
                    i + 1,
                    outfits.get(i),
                    displayedSuitabilities.get(i)));
            if (i < outfits.size() - 1) {
                rankingsPanel.add(Box.createVerticalStrut(12));
            }
        }

        rankingsPanel.revalidate();
        rankingsPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            Container parent = rankingsPanel.getParent();
            if (parent instanceof JViewport) {
                ((JViewport) parent).setViewPosition(new Point(0, 0));
            }
        });
    }

    private JPanel createRankedOutfitPanel(int rank, OutfitRecommendation outfit, int suitability) {
        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(UITheme.CARD);

        Color rankColor = rank == 1 ? new Color(226, 165, 42)
                : rank == 2 ? new Color(125, 135, 150)
                : new Color(170, 108, 70);

        outer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(rankColor, 2),
                        rank + "위 코디  |  추천 적합도 " + suitability + "%",
                        0,
                        0,
                        new Font("맑은 고딕", Font.BOLD, 15),
                        rankColor),
                new EmptyBorder(10, 10, 10, 10)));

        JPanel cardPanel = new JPanel(new GridLayout(
                1,
                outfit.getHat() == null ? 3 : 4,
                10,
                0));
        cardPanel.setBackground(UITheme.CARD);
        cardPanel.add(createRecommendationCard(ClothingConstants.CATEGORY_TOP, outfit.getTop()));
        cardPanel.add(createRecommendationCard(ClothingConstants.CATEGORY_BOTTOM, outfit.getBottom()));
        cardPanel.add(createRecommendationCard(ClothingConstants.CATEGORY_SHOES, outfit.getShoes()));
        if (outfit.getHat() != null) {
            cardPanel.add(createRecommendationCard(ClothingConstants.CATEGORY_HAT, outfit.getHat()));
        }

        JTextArea reasonArea = new JTextArea("추천 이유\n" + outfit.getReason());
        reasonArea.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setEditable(false);
        reasonArea.setOpaque(false);
        reasonArea.setRows(5);
        reasonArea.setBorder(new EmptyBorder(8, 5, 5, 5));

        JButton likeButton = new JButton("좋아요");
        JButton dislikeButton = new JButton("별로예요");
        UITheme.stylePrimaryButton(likeButton);
        UITheme.styleSecondaryButton(dislikeButton);

        likeButton.addActionListener(e -> recordFeedback(
                rank,
                outfit,
                true,
                likeButton,
                dislikeButton));
        dislikeButton.addActionListener(e -> recordFeedback(
                rank,
                outfit,
                false,
                likeButton,
                dislikeButton));

        JPanel feedbackPanel = new JPanel();
        feedbackPanel.setBackground(UITheme.CARD);
        feedbackPanel.add(likeButton);
        feedbackPanel.add(dislikeButton);

        JPanel lowerPanel = new JPanel(new BorderLayout());
        lowerPanel.setBackground(UITheme.CARD);
        lowerPanel.add(reasonArea, BorderLayout.CENTER);
        lowerPanel.add(feedbackPanel, BorderLayout.SOUTH);

        outer.add(cardPanel, BorderLayout.CENTER);
        outer.add(lowerPanel, BorderLayout.SOUTH);
        return outer;
    }

    private void recordFeedback(
            int rank,
            OutfitRecommendation outfit,
            boolean liked,
            JButton likeButton,
            JButton dislikeButton) {

        boolean applied = userPreferenceManager.recordFeedback(outfit, liked);
        likeButton.setEnabled(false);
        dislikeButton.setEnabled(false);

        if (applied) {
            MessageUtil.info(
                    this,
                    rank + "위 코디의 "
                            + (liked ? "취향" : "비선호")
                            + " 정보를 저장했습니다.\n"
                            + "개별 의류와 아이템 조합도 다음 추천에 반영됩니다.",
                    liked ? "좋아요 저장 완료" : "별로예요 저장 완료");
        } else {
            MessageUtil.info(
                    this,
                    "같은 코디에 대한 선호도가 이미 최대한 반영되어 있습니다.",
                    "피드백 반영 한도");
        }
    }

    private JPanel createRecommendationCard(String categoryTitle, ClothingItem item) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(UITheme.CARD);
        card.setPreferredSize(new Dimension(250, 500));
        card.setMinimumSize(new Dimension(230, 470));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(10, 10, 10, 10)));

        JLabel categoryLabel = new JLabel(categoryTitle, SwingConstants.CENTER);
        categoryLabel.setFont(new Font("맑은 고딕", Font.BOLD, 16));

        JLabel imageLabel = new JLabel(
                ImageManager.loadScaledImage(item.getImagePath(), 190, 230),
                SwingConstants.CENTER);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(210, 250));

        String infoText = "<html><div style='text-align:center;'>"
                + "<b>" + safeText(item.getName()) + "</b><br>"
                + "색상: " + safeText(item.getColor()) + "<br>"
                + "두께: " + safeText(item.getThickness()) + "<br>"
                + "계절: " + safeText(item.getSeasons()) + "<br>"
                + "소재: " + safeText(item.getMaterial()) + "<br>"
                + "핏: " + safeText(item.getFit()) + "<br>"
                + "스타일: " + safeText(item.getStyle())
                + (item.isWaterproof() ? "<br>생활 방수 가능" : "")
                + "</div></html>";

        JLabel infoLabel = new JLabel(infoText, SwingConstants.CENTER);
        infoLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        card.add(categoryLabel, BorderLayout.NORTH);
        card.add(imageLabel, BorderLayout.CENTER);
        card.add(infoLabel, BorderLayout.SOUTH);
        return card;
    }

    private String safeText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "정보 없음";
        }
        return value.trim();
    }
}
