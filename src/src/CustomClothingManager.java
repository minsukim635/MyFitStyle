import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CustomClothingManager {

    private final String customClothesFileName;
    private static final String SEPARATOR = "\t";
    private static final int FIELD_COUNT = 11;

    public CustomClothingManager() {
        this(AppFiles.CUSTOM_CLOTHES_FILE);
    }

    CustomClothingManager(String customClothesFileName) {
        this.customClothesFileName = customClothesFileName;
    }

    public void saveCustomClothes(List<ClothingItem> items) {
        try {
            SafeFileStorage.writeTextAtomically(customClothesFileName, writer -> {
                for (ClothingItem item : items) {
                    if (item == null || !item.isCustomItem()) {
                        continue;
                    }

                    writer.write(sanitize(item.getName()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getImagePath()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getCategory()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getColor()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getThickness()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getStyle()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getSeasons()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getMaterial()));
                    writer.write(SEPARATOR);
                    writer.write(sanitize(item.getFit()));
                    writer.write(SEPARATOR);
                    writer.write(Boolean.toString(item.isWaterproof()));
                    writer.write(SEPARATOR);
                    writer.write(Boolean.toString(item.isCustomItem()));
                    writer.newLine();
                }
            });
        } catch (IOException e) {
            AppLogger.error("사용자 의류 저장 실패: " + e.getMessage());
        }
    }

    public ArrayList<ClothingItem> loadCustomClothes() {
        ArrayList<ClothingItem> items = new ArrayList<>();
        File customClothesFile = SafeFileStorage.findReadableFile(customClothesFileName);

        if (!customClothesFile.exists()) {
            return items;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(customClothesFile))) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.trim().isEmpty()) {
                    continue;
                }

                try {
                    ClothingItem item = parseLine(line);

                    if (!containsDuplicate(items, item)) {
                        items.add(item);
                    }
                } catch (IllegalArgumentException e) {
                    AppLogger.info(
                            "사용자 의류 복원 실패: "
                                    + lineNumber
                                    + "번 줄, "
                                    + e.getMessage());
                }
            }

        } catch (IOException e) {
            AppLogger.info("사용자 의류 복원 실패: 파일 읽기 오류, " + e.getMessage());
        }

        return items;
    }

    public void addCustomClothing(ClothingItem item) {
        ArrayList<ClothingItem> items = loadCustomClothes();

        if (!containsDuplicate(items, item)) {
            items.add(item);
        }

        saveCustomClothes(items);
    }

    public void removeCustomClothing(ClothingItem item) {
        ArrayList<ClothingItem> items = loadCustomClothes();

        items.removeIf(existingItem -> isSameClothing(existingItem, item));
        saveCustomClothes(items);
    }

    private ClothingItem parseLine(String line) {
        String[] values = line.split(SEPARATOR, -1);

        if (values.length != FIELD_COUNT) {
            throw new IllegalArgumentException(
                    "필드 개수 오류(" + values.length + "개)");
        }

        boolean waterproof = parseBoolean(values[9], "waterproof");
        parseBoolean(values[10], "customItem");

        return new ClothingItem(
                values[0],
                values[2],
                values[3],
                values[4],
                values[5],
                values[1],
                values[6],
                values[7],
                values[8],
                waterproof,
                true);
    }

    private boolean parseBoolean(String value, String fieldName) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IllegalArgumentException(fieldName + " 값 오류: " + value);
    }

    private boolean containsDuplicate(List<ClothingItem> items, ClothingItem targetItem) {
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
        if (first == null || second == null) {
            return false;
        }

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
