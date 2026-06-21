import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

@SuppressWarnings("serial")
public class MainGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private final Catalog catalog;
    private final Closet closet;
    private final CustomClothingManager customClothingManager;
    private final RegionCatalog regionCatalog;
    private final KmaWeatherService kmaWeatherService;
    private final RecommendationEngine recommendationEngine;
    private final UserPreferenceManager userPreferenceManager;
    private final UserProfileManager userProfileManager;

    private CatalogPanel catalogPanel;
    private ClosetPanel closetPanel;
    private UserProfilePanel userProfilePanel;
    private CustomClothingController customClothingController;
    private JButton recommendButton;

    public MainGUI() {
        catalog = new Catalog();
        customClothingManager = new CustomClothingManager();
        catalog.addClothingItems(customClothingManager.loadCustomClothes());
        closet = new Closet(catalog);

        regionCatalog = new RegionCatalog();
        kmaWeatherService = new KmaWeatherService();
        userPreferenceManager = new UserPreferenceManager();
        userProfileManager = new UserProfileManager();
        recommendationEngine = new RecommendationEngine(userPreferenceManager);

        UITheme.applyGlobalStyle();
        setTitle("MyFitStyle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        AppWindowManager.applyMainWindowSize(this);

        initializeGUI();
        initializeCustomClothingController();
        setVisible(true);
    }

    private void initializeGUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(18, 18, 18, 18));
        mainPanel.setBackground(UITheme.BACKGROUND);

        mainPanel.add(createTitlePanel(), BorderLayout.NORTH);
        mainPanel.add(createCenterPanel(), BorderLayout.CENTER);
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout(12, 4));
        titlePanel.setBackground(UITheme.NAVY);
        titlePanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel("MyFitStyle");
        titleLabel.setFont(new Font("맑은 고딕", Font.BOLD, 30));
        titleLabel.setForeground(Color.WHITE);

        JLabel descriptionLabel = new JLabel("날씨와 취향을 반영한 나만의 데일리 코디 추천");
        descriptionLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 14));
        descriptionLabel.setForeground(new Color(218, 228, 244));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(descriptionLabel);

        JLabel badge = new JLabel("  SMART OUTFIT  ");
        badge.setFont(new Font("맑은 고딕", Font.BOLD, 12));
        badge.setForeground(Color.WHITE);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120, 150, 196)),
                new EmptyBorder(7, 10, 7, 10)));

        titlePanel.add(textPanel, BorderLayout.WEST);
        titlePanel.add(badge, BorderLayout.EAST);
        return titlePanel;
    }

    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBackground(UITheme.BACKGROUND);

        catalogPanel = new CatalogPanel(
                catalog,
                this::addItemToCloset,
                item -> customClothingController.deleteCustomClothing(item),
                () -> customClothingController.chooseAndRegister());

        userProfilePanel = new UserProfilePanel(
                this,
                regionCatalog,
                userProfileManager);

        closetPanel = new ClosetPanel(this, closet);

        JPanel rightPanel = new JPanel(new BorderLayout(12, 12));
        rightPanel.setBackground(UITheme.BACKGROUND);
        rightPanel.add(userProfilePanel, BorderLayout.NORTH);
        rightPanel.add(closetPanel, BorderLayout.CENTER);

        centerPanel.add(catalogPanel);
        centerPanel.add(rightPanel);
        return centerPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottomPanel.setBackground(UITheme.BACKGROUND);

        recommendButton = new JButton("오늘의 코디 추천");
        recommendButton.setFont(new Font("맑은 고딕", Font.BOLD, 16));
        recommendButton.setPreferredSize(new Dimension(230, 48));
        UITheme.stylePrimaryButton(recommendButton);
        recommendButton.addActionListener(e -> recommendOutfit());
        bottomPanel.add(recommendButton);
        return bottomPanel;
    }

    private void initializeCustomClothingController() {
        customClothingController = new CustomClothingController(
                this,
                catalog,
                closet,
                customClothingManager,
                () -> catalogPanel.showCategory("전체"),
                catalogPanel::refresh,
                closetPanel::refresh);
    }

    private void addItemToCloset(ClothingItem item) {
        if (isAlreadyInCloset(item)) {
            MessageUtil.info(
                    this,
                    item.getName() + "은 이미 내 옷장에 있습니다.",
                    "중복된 옷");
            return;
        }

        closet.addItem(item);
        closetPanel.refresh();
        MessageUtil.info(
                this,
                item.getName() + "을(를) 내 옷장에 추가했습니다.",
                "옷 추가");
    }

    private boolean isAlreadyInCloset(ClothingItem target) {
        for (ClothingItem item : closet.getAllItems()) {
            if (isSameClothing(item, target)) {
                return true;
            }
        }
        return false;
    }

    private boolean isSameClothing(ClothingItem first, ClothingItem second) {
        String firstPath = first.getImagePath();
        String secondPath = second.getImagePath();
        if (firstPath != null && secondPath != null && firstPath.equals(secondPath)) {
            return true;
        }
        return first.getName().equals(second.getName())
                && first.getCategory().equals(second.getCategory());
    }

    private void recommendOutfit() {
        UserProfile userProfile = userProfilePanel.getCurrentProfile();
        if (userProfile == null) {
            MessageUtil.warning(
                    this,
                    "먼저 사용자 정보를 저장해주세요.",
                    "사용자 정보 필요");
            return;
        }

        if (closet.isEmpty()) {
            MessageUtil.warning(
                    this,
                    "내 옷장에 옷을 먼저 추가해주세요.",
                    "옷장 정보 필요");
            return;
        }

        String missingCategories = findMissingRequiredCategories();
        if (!missingCategories.isEmpty()) {
            MessageUtil.warning(
                    this,
                    "추천에 필요한 카테고리가 부족합니다.\n"
                            + "부족한 항목: " + missingCategories
                            + "\n\n카탈로그에서 해당 옷을 내 옷장에 추가해주세요.",
                    "추천 준비 필요");
            return;
        }

        RegionInfo selectedRegion = userProfilePanel.getSelectedRegion();
        if (selectedRegion == null) {
            MessageUtil.warning(
                    this,
                    "지역을 선택해주세요.",
                    "지역 선택 필요");
            return;
        }

        setRecommendationLoading(true);
        SwingWorker<KmaRecommendationResult, Void> worker =
                new SwingWorker<KmaRecommendationResult, Void>() {
                    @Override
                    protected KmaRecommendationResult doInBackground() throws Exception {
                        KmaWeatherInfo weather = kmaWeatherService.getCurrentWeather(
                                selectedRegion.getNx(), selectedRegion.getNy());
                        List<OutfitRecommendation> outfits = recommendationEngine.recommendTop3(
                                closet,
                                userProfile,
                                weather.getTemperature());
                        return new KmaRecommendationResult(selectedRegion, weather, outfits);
                    }

                    @Override
                    protected void done() {
                        setRecommendationLoading(false);
                        try {
                            KmaRecommendationResult result = get();
                            List<OutfitRecommendation> outfits = result.getOutfitRecommendations();
                            if (outfits.isEmpty() || !outfits.get(0).isComplete()) {
                                MessageUtil.warning(
                                        MainGUI.this,
                                        "추천에 필요한 옷이 부족합니다.\n상의, 하의, 신발을 각각 추가해주세요.",
                                        "추천 불가");
                                return;
                            }
                            showRecommendationDialog(
                                    result.getRegionInfo(),
                                    result.getWeatherInfo(),
                                    outfits,
                                    userProfile);
                        } catch (Exception e) {
                            Throwable cause = e.getCause();
                            String message = cause != null && cause.getMessage() != null
                                    ? cause.getMessage()
                                    : e.getMessage();
                            MessageUtil.error(
                                    MainGUI.this,
                                    "기상청 날씨 또는 추천 정보를 불러오지 못했습니다.\n" + message,
                                    "오류");
                        }
                    }
                };
        worker.execute();
    }

    private String findMissingRequiredCategories() {
        StringBuilder missing = new StringBuilder();
        for (String category : new String[]{ClothingConstants.CATEGORY_TOP, ClothingConstants.CATEGORY_BOTTOM, ClothingConstants.CATEGORY_SHOES}) {
            if (closet.getClothesByCategory(category).isEmpty()) {
                if (missing.length() > 0) {
                    missing.append(", ");
                }
                missing.append(category);
            }
        }
        return missing.toString();
    }

    private void setRecommendationLoading(boolean loading) {
        recommendButton.setEnabled(!loading);
        recommendButton.setText(loading ? "기상청 날씨 확인 중..." : "오늘의 코디 추천");
    }

    private void showRecommendationDialog(
            RegionInfo region,
            KmaWeatherInfo weather,
            List<OutfitRecommendation> outfits,
            UserProfile userProfile) {
        RecommendationDialog dialog = new RecommendationDialog(
                this,
                recommendationEngine,
                userPreferenceManager,
                closet,
                userProfile,
                region,
                weather,
                outfits);
        dialog.showDialog();
    }
}
