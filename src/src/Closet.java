import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Closet {

    private final String closetFileName;
    private static final String SEPARATOR = "\t";

    private final ArrayList<ClothingItem> items;
    private final Catalog catalog;

    public Closet() {
        this(null, AppFiles.CLOSET_FILE);
    }

    public Closet(Catalog catalog) {
        this(catalog, AppFiles.CLOSET_FILE);
    }

    Closet(Catalog catalog, String closetFileName) {
        items = new ArrayList<>();
        this.catalog = catalog;
        this.closetFileName = closetFileName;
        loadFromFile();
    }

    public void addItem(ClothingItem item) {
        if (item == null) {
            return;
        }

        if (containsClothingItem(item)) {
            AppLogger.info("이미 옷장에 있는 항목: " + item.getName());
            return;
        }

        items.add(item);
        saveToFile();

        AppLogger.info("옷장 저장 성공: " + item.getName());
        AppLogger.info("현재 옷장 개수: " + items.size());
    }

    public void removeItem(ClothingItem item) {
        if (item == null) {
            return;
        }

        boolean removed = items.remove(item);

        if (!removed) {
            removed = removeByImagePath(item.getImagePath());
        }

        if (removed) {
            saveToFile();

            AppLogger.info("옷장 삭제: " + item.getName());
            AppLogger.info("현재 옷장 개수: " + items.size());
        }
    }

    public ArrayList<ClothingItem> getAllItems() {
        return items;
    }

    public ArrayList<ClothingItem> getItemsByCategory(String category) {
        ArrayList<ClothingItem> result = new ArrayList<>();

        for (ClothingItem item : items) {
            if (item.getCategory().equals(category)) {
                result.add(item);
            }
        }

        return result;
    }

    public ArrayList<ClothingItem> getClothesByCategory(String category) {
        return getItemsByCategory(category);
    }

    public int getSize() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    private void saveToFile() {
        try {
            SafeFileStorage.writeTextAtomically(closetFileName, writer -> {
                for (ClothingItem item : items) {
                    writer.write(sanitize(item.getName()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getCategory()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getColor()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getThickness()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getStyle()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getImagePath()));
                    writer.newLine();
                }
            });
        } catch (IOException e) {
            AppLogger.error("옷장 파일 저장 실패: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        File closetFile = SafeFileStorage.findReadableFile(closetFileName);

        if (!closetFile.exists()) {
            AppLogger.info("저장된 옷장 파일이 없습니다.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(closetFile))) {

            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] values = line.split(SEPARATOR, -1);

                if (values.length != 6) {
                    AppLogger.info("잘못된 옷장 데이터 건너뜀: " + line);
                    continue;
                }

                ClothingItem item = new ClothingItem(
                        values[0],
                        values[1],
                        values[2],
                        values[3],
                        values[4],
                        values[5]);
                ClothingItem catalogItem = findCatalogItem(item);

                if (catalogItem != null) {
                    item = catalogItem;
                }

                if (!containsClothingItem(item)) {
                    items.add(item);
                }
            }

            AppLogger.info("옷장 불러오기 성공: " + items.size() + "개");

        } catch (IOException e) {
            AppLogger.info("옷장 파일 불러오기 실패: " + e.getMessage());
        }
    }

    private boolean containsClothingItem(ClothingItem targetItem) {
        if (targetItem == null) {
            return true;
        }

        for (ClothingItem item : items) {
            if (isSameClothing(item, targetItem)) {
                return true;
            }
        }

        return false;
    }

    private boolean isSameClothing(ClothingItem first, ClothingItem second) {
        String firstImagePath = first.getImagePath();
        String secondImagePath = second.getImagePath();

        if (firstImagePath != null
                && secondImagePath != null
                && firstImagePath.equals(secondImagePath)) {

            return true;
        }

        return equalsText(first.getName(), second.getName())
                && equalsText(first.getCategory(), second.getCategory());
    }

    private boolean equalsText(String first, String second) {
        if (first == null) {
            return second == null;
        }

        return first.equals(second);
    }

    private boolean removeByImagePath(String imagePath) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getImagePath() != null
                    && items.get(i).getImagePath().equals(imagePath)) {
                items.remove(i);
                return true;
            }
        }

        return false;
    }

    private ClothingItem findCatalogItem(ClothingItem item) {
        if (catalog == null) {
            return null;
        }

        return catalog.findMatchingItem(item);
    }

    private String sanitize(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\t", " ")
                .replace("\r", " ")
                .replace("\n", " ");
    }
}
