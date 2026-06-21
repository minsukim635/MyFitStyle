import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;

/**
 * 사용자 직접 등록 의류의 선택, 등록, 영구 삭제 흐름을 담당한다.
 * MainGUI는 화면 배치와 새로고침만 담당하도록 책임을 분리한다.
 */
public class CustomClothingController {

    private final JFrame parent;
    private final Catalog catalog;
    private final Closet closet;
    private final CustomClothingManager customClothingManager;
    private final Runnable refreshAllCatalog;
    private final Runnable refreshCurrentCatalog;
    private final Runnable refreshCloset;

    public CustomClothingController(
            JFrame parent,
            Catalog catalog,
            Closet closet,
            CustomClothingManager customClothingManager,
            Runnable refreshAllCatalog,
            Runnable refreshCurrentCatalog,
            Runnable refreshCloset) {

        this.parent = parent;
        this.catalog = catalog;
        this.closet = closet;
        this.customClothingManager = customClothingManager;
        this.refreshAllCatalog = refreshAllCatalog;
        this.refreshCurrentCatalog = refreshCurrentCatalog;
        this.refreshCloset = refreshCloset;
    }

    public void chooseAndRegister() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("추가할 옷 사진 선택");
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "이미지 파일 (*.png, *.jpg, *.jpeg)",
                "png", "jpg", "jpeg"));

        int result = fileChooser.showOpenDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        if (!isSupportedImageFile(selectedFile)) {
            MessageUtil.warning(
                    parent,
                    "PNG, JPG, JPEG 이미지 파일만 선택할 수 있습니다.",
                    "파일 형식 오류");
            return;
        }

        CustomClothingDialog dialog = new CustomClothingDialog(
                parent,
                selectedFile,
                this::registerCustomClothing);
        dialog.setVisible(true);
    }

    public void deleteCustomClothing(ClothingItem item) {
        if (item == null || !item.isCustomItem()) {
            MessageUtil.warning(
                    parent,
                    "기본 샘플 옷은 삭제할 수 없습니다.",
                    "삭제 불가");
            return;
        }

        String message = "'" + item.getName()
                + "'을(를) 정말 삭제하시겠습니까?\n\n"
                + "카탈로그, 옷장, 저장 파일과 복사된 이미지에서 제거됩니다.\n"
                + "삭제 후에는 복구할 수 없습니다.";

        if (!MessageUtil.confirmWarning(
                parent,
                message,
                "직접 등록 옷 삭제")) {
            return;
        }

        closet.removeItem(item);
        boolean removedFromCatalog = catalog.removeClothingItem(item);

        if (!removedFromCatalog) {
            MessageUtil.error(
                    parent,
                    "카탈로그에서 해당 옷을 찾지 못했습니다.",
                    "삭제 실패");
            refreshCloset.run();
            return;
        }

        customClothingManager.removeCustomClothing(item);
        boolean imageDeleted = deleteCustomImageFile(item.getImagePath());

        refreshCurrentCatalog.run();
        refreshCloset.run();

        String resultMessage = "직접 등록한 옷을 삭제했습니다.";
        if (!imageDeleted) {
            resultMessage += "\n단, 이미지 파일은 없거나 삭제하지 못했습니다.";
        }

        MessageUtil.info(
                parent,
                resultMessage,
                "삭제 완료");
    }

    private void registerCustomClothing(ClothingItem item) {
        catalog.addClothingItem(item);
        customClothingManager.saveCustomClothes(catalog.getItems());
        closet.addItem(item);

        refreshAllCatalog.run();
        refreshCloset.run();

        MessageUtil.info(
                parent,
                "내 옷이 성공적으로 등록되었습니다.",
                "내 옷 등록");
    }

    private boolean isSupportedImageFile(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".png")
                || fileName.endsWith(".jpg")
                || fileName.endsWith(".jpeg");
    }

    private boolean deleteCustomImageFile(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return false;
        }

        try {
            File imageFile = new File(imagePath);
            File userAddedDirectory = new File("catalog_images/user_added");

            String imageCanonicalPath = imageFile.getCanonicalPath();
            String directoryCanonicalPath = userAddedDirectory.getCanonicalPath();
            boolean isInsideUserAddedDirectory = imageCanonicalPath.startsWith(
                    directoryCanonicalPath + File.separator);

            if (!isInsideUserAddedDirectory) {
                AppLogger.info(
                        "사용자 등록 이미지 폴더 밖의 파일은 삭제하지 않음: "
                                + imagePath);
                return false;
            }

            return imageFile.exists() && imageFile.delete();
        } catch (IOException e) {
            AppLogger.info("사용자 등록 이미지 삭제 실패: " + e.getMessage());
            return false;
        }
    }
}
