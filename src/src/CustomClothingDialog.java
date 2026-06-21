import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

@SuppressWarnings("serial")
public class CustomClothingDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final String USER_ADDED_IMAGE_DIR = "catalog_images/user_added";
    private static final String OTHER_COLOR = ClothingConstants.MATERIAL_OTHER;

    private final File selectedImageFile;
    private final Consumer<ClothingItem> registrationHandler;

    private JTextField nameField;
    private JComboBox<String> categoryComboBox;
    private JComboBox<String> colorComboBox;
    private JLabel customColorLabel;
    private JTextField customColorField;
    private JComboBox<String> thicknessComboBox;
    private JComboBox<String> materialComboBox;
    private JComboBox<String> fitComboBox;
    private JCheckBox waterproofCheckBox;
    private List<JCheckBox> seasonCheckBoxes;
    private List<JCheckBox> styleCheckBoxes;

    public CustomClothingDialog(
            Frame owner,
            File selectedImageFile,
            Consumer<ClothingItem> registrationHandler) {
        super(owner, "내 옷 등록", true);
        this.selectedImageFile = selectedImageFile;
        this.registrationHandler = registrationHandler;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setContentPane(createContentPanel());
        pack();
        setMinimumSize(new Dimension(460, 620));
        AppWindowManager.applyDialogSize(this, Math.max(500, getWidth()), Math.max(760, getHeight()));
    }

    private JPanel createContentPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        mainPanel.add(createPreviewPanel(), BorderLayout.NORTH);
        mainPanel.add(createFormPanel(), BorderLayout.CENTER);
        mainPanel.add(createButtonPanel(), BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createPreviewPanel() {
        JPanel previewPanel = new JPanel(new BorderLayout(5, 5));

        JLabel imageLabel = new JLabel(
                createScaledImageIcon(selectedImageFile, 250, 250),
                SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(260, 260));

        JLabel fileNameLabel = new JLabel(
                selectedImageFile.getName(),
                SwingConstants.CENTER);
        fileNameLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));

        previewPanel.add(imageLabel, BorderLayout.CENTER);
        previewPanel.add(fileNameLabel, BorderLayout.SOUTH);

        return previewPanel;
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        nameField = new JTextField();
        categoryComboBox = new JComboBox<>(new String[] {
                ClothingConstants.CATEGORY_TOP, ClothingConstants.CATEGORY_BOTTOM, ClothingConstants.CATEGORY_SHOES, ClothingConstants.CATEGORY_HAT
        });
        colorComboBox = new JComboBox<>(new String[] {
                "검정", "흰색", "회색", "차콜", "아이보리", "베이지", "브라운", "네이비",
                "블루", "연청", "중청", "흑청", "카키", "올리브", "그린", "버건디",
                "레드", "오렌지", "옐로우", "보라", "실버", OTHER_COLOR
        });
        customColorLabel = new JLabel("직접 색상 입력");
        customColorLabel.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        customColorField = new JTextField();
        setCustomColorInputVisible(false);
        colorComboBox.addActionListener(e -> updateCustomColorInputState());
        thicknessComboBox = new JComboBox<>(new String[] {
                ClothingConstants.THICKNESS_THIN, ClothingConstants.THICKNESS_MEDIUM, ClothingConstants.THICKNESS_THICK, ClothingConstants.THICKNESS_VERY_THICK
        });
        materialComboBox = new JComboBox<>(new String[] {
                ClothingConstants.MATERIAL_COTTON, ClothingConstants.MATERIAL_DENIM, ClothingConstants.MATERIAL_LINEN, ClothingConstants.MATERIAL_KNIT, ClothingConstants.MATERIAL_WOOL, ClothingConstants.MATERIAL_NYLON, ClothingConstants.MATERIAL_POLYESTER,
                ClothingConstants.MATERIAL_LEATHER, ClothingConstants.MATERIAL_SUEDE, ClothingConstants.MATERIAL_MESH, ClothingConstants.MATERIAL_OTHER
        });
        fitComboBox = new JComboBox<>(new String[] {
                ClothingConstants.FIT_SLIM, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_OVERSIZED, ClothingConstants.FIT_WIDE, ClothingConstants.FIT_CROPPED, ClothingConstants.FIT_NOT_APPLICABLE
        });
        waterproofCheckBox = new JCheckBox("생활 방수 가능");

        seasonCheckBoxes = createCheckBoxes(new String[] {
                ClothingConstants.SEASON_SPRING, ClothingConstants.SEASON_SUMMER, ClothingConstants.SEASON_AUTUMN, ClothingConstants.SEASON_WINTER
        });
        styleCheckBoxes = createCheckBoxes(new String[] {
                ClothingConstants.STYLE_CASUAL, ClothingConstants.STYLE_MINIMAL, ClothingConstants.STYLE_DANDY, ClothingConstants.STYLE_STREET, ClothingConstants.STYLE_SPORTY, ClothingConstants.STYLE_FORMAL
        });

        int row = 0;
        addFormRow(formPanel, gbc, row++, "옷 이름", nameField);
        addFormRow(formPanel, gbc, row++, "카테고리", categoryComboBox);
        addFormRow(formPanel, gbc, row++, "대표 색상", colorComboBox);
        addCustomColorInputRow(formPanel, gbc, row++);
        addFormRow(formPanel, gbc, row++, "두께", thicknessComboBox);
        addFormRow(formPanel, gbc, row++, "계절", createCheckBoxPanel(seasonCheckBoxes, 4));
        addFormRow(formPanel, gbc, row++, "스타일", createCheckBoxPanel(styleCheckBoxes, 3));
        addFormRow(formPanel, gbc, row++, "소재", materialComboBox);
        addFormRow(formPanel, gbc, row++, "핏", fitComboBox);
        addFormRow(formPanel, gbc, row, "방수 여부", waterproofCheckBox);

        return formPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton registerButton = new JButton("등록");
        JButton cancelButton = new JButton("취소");

        registerButton.addActionListener(e -> registerCustomClothing());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        return buttonPanel;
    }

    private void addFormRow(
            JPanel formPanel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            Component inputComponent) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("맑은 고딕", Font.PLAIN, 13));
        formPanel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(inputComponent, gbc);
    }

    private void addCustomColorInputRow(
            JPanel formPanel,
            GridBagConstraints gbc,
            int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(customColorLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        formPanel.add(customColorField, gbc);
    }

    private void updateCustomColorInputState() {
        boolean useCustomColor = OTHER_COLOR.equals(
                colorComboBox.getSelectedItem());

        setCustomColorInputVisible(useCustomColor);

        if (useCustomColor) {
            SwingUtilities.invokeLater(() -> customColorField.requestFocusInWindow());
        } else {
            customColorField.setText("");
        }

        revalidate();
        repaint();
    }

    private void setCustomColorInputVisible(boolean visible) {
        customColorLabel.setVisible(visible);
        customColorField.setVisible(visible);
        customColorField.setEnabled(visible);
    }

    private List<JCheckBox> createCheckBoxes(String[] values) {
        List<JCheckBox> checkBoxes = new ArrayList<>();

        for (String value : values) {
            checkBoxes.add(new JCheckBox(value));
        }

        return checkBoxes;
    }

    private JPanel createCheckBoxPanel(List<JCheckBox> checkBoxes, int columns) {
        JPanel panel = new JPanel(new GridLayout(0, columns, 4, 2));

        for (JCheckBox checkBox : checkBoxes) {
            panel.add(checkBox);
        }

        return panel;
    }

    private void registerCustomClothing() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showValidationMessage("옷 이름을 입력해주세요.");
            return;
        }

        String color = getSelectedColor();

        if (color == null) {
            return;
        }

        String seasons = joinSelectedValues(seasonCheckBoxes);

        if (seasons.isEmpty()) {
            showValidationMessage("계절을 하나 이상 선택해주세요.");
            return;
        }

        String styles = joinSelectedValues(styleCheckBoxes);

        if (styles.isEmpty()) {
            showValidationMessage("스타일을 하나 이상 선택해주세요.");
            return;
        }

        String copiedImagePath;

        try {
            copiedImagePath = copyImageFile();
        } catch (IOException e) {
            MessageUtil.error(
                    this,
                    "이미지 파일을 저장하는 중 오류가 발생했습니다.",
                    "이미지 저장 오류");
            return;
        }

        ClothingItem item = new ClothingItem(
                name,
                (String) categoryComboBox.getSelectedItem(),
                color,
                (String) thicknessComboBox.getSelectedItem(),
                styles,
                copiedImagePath,
                seasons,
                (String) materialComboBox.getSelectedItem(),
                (String) fitComboBox.getSelectedItem(),
                waterproofCheckBox.isSelected(),
                true);

        registrationHandler.accept(item);
        dispose();
    }

    private String getSelectedColor() {
        String selectedColor = (String) colorComboBox.getSelectedItem();

        if (!OTHER_COLOR.equals(selectedColor)) {
            return sanitizeText(selectedColor).trim();
        }

        String customColor = sanitizeText(customColorField.getText()).trim();

        if (customColor.isEmpty()) {
            showValidationMessage("직접 색상을 입력해주세요.");
            return null;
        }

        return customColor;
    }

    private void showValidationMessage(String message) {
        MessageUtil.warning(
                this,
                message,
                "입력 오류");
    }

    private String joinSelectedValues(List<JCheckBox> checkBoxes) {
        List<String> selectedValues = new ArrayList<>();

        for (JCheckBox checkBox : checkBoxes) {
            if (checkBox.isSelected()) {
                selectedValues.add(checkBox.getText());
            }
        }

        return String.join(" / ", selectedValues);
    }

    private String sanitizeText(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\t", " ")
                .replace("\r", " ")
                .replace("\n", " ");
    }

    private String copyImageFile() throws IOException {
        Path targetDirectory = Path.of(USER_ADDED_IMAGE_DIR);
        Files.createDirectories(targetDirectory);

        String extension = getFileExtension(selectedImageFile.getName());
        Path targetFile = createUniqueTargetPath(targetDirectory, extension);

        Files.copy(
                selectedImageFile.toPath(),
                targetFile,
                StandardCopyOption.COPY_ATTRIBUTES);

        return targetFile.toString().replace(File.separatorChar, '/');
    }

    private Path createUniqueTargetPath(Path targetDirectory, String extension) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS")
                .format(new Date());
        String fileName = "custom_" + timestamp + extension;
        Path targetFile = targetDirectory.resolve(fileName);
        int counter = 1;

        while (Files.exists(targetFile)) {
            fileName = "custom_" + timestamp + "_" + counter + extension;
            targetFile = targetDirectory.resolve(fileName);
            counter++;
        }

        return targetFile;
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex < 0) {
            return ".png";
        }

        return fileName.substring(dotIndex).toLowerCase();
    }

    private ImageIcon createScaledImageIcon(
            File file,
            int maxWidth,
            int maxHeight) {
        try {
            BufferedImage originalImage = ImageIO.read(file);

            if (originalImage == null) {
                return null;
            }

            double widthRatio = (double) maxWidth / originalImage.getWidth();
            double heightRatio = (double) maxHeight / originalImage.getHeight();
            double scaleRatio = Math.min(widthRatio, heightRatio);

            int scaledWidth = Math.max(
                    1,
                    (int) Math.round(originalImage.getWidth() * scaleRatio));
            int scaledHeight = Math.max(
                    1,
                    (int) Math.round(originalImage.getHeight() * scaleRatio));

            Image scaledImage = originalImage.getScaledInstance(
                    scaledWidth,
                    scaledHeight,
                    Image.SCALE_SMOOTH);

            return new ImageIcon(scaledImage);
        } catch (IOException e) {
            return null;
        }
    }
}
