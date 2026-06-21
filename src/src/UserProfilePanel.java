import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

@SuppressWarnings("serial")
public class UserProfilePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JFrame parent;
    private final RegionCatalog regionCatalog;
    private final UserProfileManager profileManager;

    private final JTextField heightField = new JTextField();
    private final JTextField weightField = new JTextField();
    private final JComboBox<RegionInfo> regionComboBox = new JComboBox<>();
    private final JComboBox<String> personalColorComboBox;
    private final JComboBox<String> preferredStyleComboBox;
    private final JLabel statusLabel = new JLabel("사용자 정보가 저장되지 않았습니다.");

    private UserProfile currentProfile;

    public UserProfilePanel(
            JFrame parent,
            RegionCatalog regionCatalog,
            UserProfileManager profileManager) {
        this.parent = parent;
        this.regionCatalog = regionCatalog;
        this.profileManager = profileManager;

        personalColorComboBox = new JComboBox<>(new String[]{
                "봄 웜톤", "여름 쿨톤", "가을 웜톤", "겨울 쿨톤"
        });
        preferredStyleComboBox = new JComboBox<>(new String[]{
                ClothingConstants.STYLE_CASUAL, ClothingConstants.STYLE_MINIMAL, ClothingConstants.STYLE_DANDY, ClothingConstants.STYLE_STREET, ClothingConstants.STYLE_SPORTY, ClothingConstants.STYLE_FORMAL
        });

        setLayout(new BorderLayout());
        UITheme.styleSectionPanel(this, "사용자 정보");
        buildForm();
        loadProfile();
    }

    private void buildForm() {
        for (RegionInfo region : regionCatalog.getRegions()) {
            regionComboBox.addItem(region);
        }
        selectRegion("경기도 용인시");

        UITheme.styleInput(heightField);
        UITheme.styleInput(weightField);
        UITheme.styleInput(regionComboBox);
        UITheme.styleInput(personalColorComboBox);
        UITheme.styleInput(preferredStyleComboBox);

        JButton saveButton = new JButton("사용자 정보 저장");
        UITheme.styleSecondaryButton(saveButton);
        saveButton.addActionListener(e -> saveProfile());

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.setBorder(new EmptyBorder(10, 12, 6, 12));
        form.setBackground(UITheme.CARD);
        form.add(new JLabel("키(cm)"));
        form.add(heightField);
        form.add(new JLabel("몸무게(kg)"));
        form.add(weightField);
        form.add(new JLabel("지역"));
        form.add(regionComboBox);
        form.add(new JLabel("퍼스널 컬러"));
        form.add(personalColorComboBox);
        form.add(new JLabel("선호 스타일"));
        form.add(preferredStyleComboBox);
        form.add(new JLabel(""));
        form.add(saveButton);

        statusLabel.setBorder(new EmptyBorder(2, 12, 12, 12));
        statusLabel.setForeground(UITheme.MUTED);
        add(form, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private void saveProfile() {
        String heightText = heightField.getText().trim();
        String weightText = weightField.getText().trim();
        RegionInfo region = getSelectedRegion();

        if (heightText.isEmpty() || weightText.isEmpty()) {
            showWarning("키와 몸무게를 모두 입력해주세요.");
            return;
        }
        if (region == null) {
            showWarning("지역을 선택해주세요.");
            return;
        }

        try {
            double height = Double.parseDouble(heightText);
            double weight = Double.parseDouble(weightText);
            if (height <= 0 || weight <= 0) {
                showWarning("키와 몸무게는 0보다 커야 합니다.");
                return;
            }

            currentProfile = new UserProfile(
                    height,
                    weight,
                    String.valueOf(personalColorComboBox.getSelectedItem()),
                    String.valueOf(preferredStyleComboBox.getSelectedItem()));
            profileManager.save(currentProfile, region);
            updateStatus("저장 완료", region.getRegionName());

            MessageUtil.info(
                    parent,
                    "사용자 정보가 저장되었습니다."
                            + "\n지역: " + region.getRegionName()
                            + "\n체형: " + currentProfile.getBodyType()
                            + "\nBMI: " + String.format("%.1f", currentProfile.calculateBMI()),
                    "저장 완료");
        } catch (NumberFormatException e) {
            MessageUtil.error(
                    parent,
                    "키와 몸무게에는 숫자만 입력해주세요.",
                    "입력 오류");
        } catch (IOException | IllegalArgumentException e) {
            MessageUtil.error(
                    parent,
                    "사용자 정보 파일을 저장하지 못했습니다.\n" + e.getMessage(),
                    "저장 오류");
        }
    }

    private void loadProfile() {
        try {
            UserProfileManager.LoadedUserProfile loaded = profileManager.load();
            if (loaded == null) {
                return;
            }
            currentProfile = loaded.getProfile();
            heightField.setText(formatNumber(currentProfile.getHeight()));
            weightField.setText(formatNumber(currentProfile.getWeight()));
            personalColorComboBox.setSelectedItem(currentProfile.getPersonalColor());
            preferredStyleComboBox.setSelectedItem(currentProfile.getPreferredStyle());
            selectRegion(loaded.getRegionName());

            RegionInfo region = getSelectedRegion();
            updateStatus("불러오기 완료",
                    region == null ? loaded.getRegionName() : region.getRegionName());
        } catch (IOException e) {
            AppLogger.info("사용자 정보 불러오기 실패: " + e.getMessage());
        }
    }

    public UserProfile getCurrentProfile() {
        return currentProfile;
    }

    public RegionInfo getSelectedRegion() {
        return (RegionInfo) regionComboBox.getSelectedItem();
    }

    private void selectRegion(String regionName) {
        if (regionName == null || regionName.isBlank()) {
            return;
        }
        for (int i = 0; i < regionComboBox.getItemCount(); i++) {
            RegionInfo region = regionComboBox.getItemAt(i);
            if (regionName.equals(region.getRegionName())) {
                regionComboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void updateStatus(String prefix, String regionName) {
        statusLabel.setText(prefix
                + " | 지역: " + regionName
                + " | 체형: " + currentProfile.getBodyType()
                + " | BMI: " + String.format("%.1f", currentProfile.calculateBMI()));
    }

    private void showWarning(String message) {
        MessageUtil.warning(
                parent,
                message,
                "입력 오류");
    }

    private String formatNumber(double value) {
        return value == Math.rint(value)
                ? String.valueOf((int) value)
                : String.valueOf(value);
    }
}
