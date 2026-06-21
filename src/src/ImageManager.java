import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * 이미지 파일 로딩, 비율 유지 크기 조절, 누락 이미지 처리를 담당한다.
 */
public final class ImageManager {

    private ImageManager() {
    }

    public static ImageIcon createScaledImageIcon(
            File file,
            int maxWidth,
            int maxHeight) throws IOException {
        BufferedImage originalImage = ImageIO.read(file);

        if (originalImage == null) {
            return null;
        }

        return scaleImage(originalImage, maxWidth, maxHeight);
    }

    public static ImageIcon loadScaledImage(
            String imagePath,
            int maxWidth,
            int maxHeight) {
        File imageFile = resolveImageFile(imagePath);

        if (!imageFile.exists()) {
            AppLogger.info(
                    "이미지 파일을 찾지 못했습니다: "
                            + imageFile.getAbsolutePath());
            return createMissingImageIcon(maxWidth, maxHeight);
        }

        try {
            BufferedImage originalImage = ImageIO.read(imageFile);

            if (originalImage == null) {
                AppLogger.info(
                        "이미지 형식을 읽지 못했습니다: "
                                + imageFile.getAbsolutePath());
                return createMissingImageIcon(maxWidth, maxHeight);
            }

            return scaleImage(originalImage, maxWidth, maxHeight);
        } catch (IOException e) {
            AppLogger.info(
                    "이미지 불러오기 오류: "
                            + imageFile.getAbsolutePath());
            e.printStackTrace();
            return createMissingImageIcon(maxWidth, maxHeight);
        }
    }

    public static ImageIcon createMissingImageIcon(
            int width,
            int height) {
        int safeWidth = Math.max(width, 120);
        int safeHeight = Math.max(height, 120);

        BufferedImage placeholder = new BufferedImage(
                safeWidth,
                safeHeight,
                BufferedImage.TYPE_INT_ARGB);

        Graphics2D graphics = placeholder.createGraphics();

        graphics.setColor(new Color(245, 245, 245));
        graphics.fillRect(0, 0, safeWidth, safeHeight);

        graphics.setColor(new Color(190, 190, 190));
        graphics.drawRect(0, 0, safeWidth - 1, safeHeight - 1);

        graphics.setColor(new Color(110, 110, 110));
        graphics.setFont(new Font("맑은 고딕", Font.BOLD, 15));

        String message = "이미지 없음";
        FontMetrics metrics = graphics.getFontMetrics();
        int textX = (safeWidth - metrics.stringWidth(message)) / 2;
        int textY = (safeHeight + metrics.getAscent()) / 2;

        graphics.drawString(message, textX, textY);
        graphics.dispose();

        return new ImageIcon(placeholder);
    }

    private static File resolveImageFile(String imagePath) {
        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            imageFile = new File(System.getProperty("user.dir"), imagePath);
        }

        return imageFile;
    }

    private static ImageIcon scaleImage(
            BufferedImage originalImage,
            int maxWidth,
            int maxHeight) {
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
    }
}
