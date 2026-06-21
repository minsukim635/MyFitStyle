import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * 사용자의 코디 피드백을 속성, 개별 의류, 아이템 조합 단위로 저장하고 조회한다.
 */
public class UserPreferenceManager {
    private final String preferenceFile;
    private final Map<String, Integer> scores = new HashMap<>();

    public UserPreferenceManager() {
        this(AppFiles.USER_PREFERENCES_FILE);
    }

    UserPreferenceManager(String preferenceFile) {
        this.preferenceFile = preferenceFile;
        load();
    }

    /**
     * 의류 하나의 속성 선호도와 개별 의류 선호도를 합산한다.
     */
    public synchronized int getItemPreferenceScore(ClothingItem item) {
        if (item == null) return 0;

        int attributeScore = 0;
        attributeScore += getScore("style", item.getStyle());
        attributeScore += getScore("color", item.getColor());
        attributeScore += getScore("fit", item.getFit());
        attributeScore += getScore("material", item.getMaterial());
        attributeScore = clamp(attributeScore, -10, 10);

        int individualItemScore = scores.getOrDefault(itemKey(item), 0);
        return clamp(attributeScore + individualItemScore, -15, 15);
    }

    /**
     * 상의·하의, 하의·신발, 전체 코디 조합에 대한 선호 점수를 반환한다.
     */
    public synchronized int getCombinationPreferenceScore(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes) {

        if (top == null || bottom == null || shoes == null) return 0;

        int score = 0;
        score += scores.getOrDefault(pairKey("topBottom", top, bottom), 0);
        score += scores.getOrDefault(pairKey("bottomShoes", bottom, shoes), 0);
        score += scores.getOrDefault(outfitKey(top, bottom, shoes), 0) * 2;
        return clamp(score, -RecommendationPolicy.COMBINATION_PREFERENCE_LIMIT, RecommendationPolicy.COMBINATION_PREFERENCE_LIMIT);
    }

    /**
     * 코디 피드백을 누적한다. 동일 코디는 -3~3 범위까지만 누적되어
     * 반복 클릭이 추천을 지나치게 지배하지 않도록 한다.
     *
     * @return 실제로 새 점수가 반영되었으면 true, 한도에 도달했으면 false
     */
    public synchronized boolean recordFeedback(OutfitRecommendation outfit, boolean liked) {
        if (outfit == null || !outfit.isComplete()) return false;

        int change = liked ? 1 : -1;
        String exactOutfitKey = outfitKey(outfit.getTop(), outfit.getBottom(), outfit.getShoes());
        int currentOutfitScore = scores.getOrDefault(exactOutfitKey, 0);
        int nextOutfitScore = clamp(
                currentOutfitScore + change,
                -RecommendationPolicy.OUTFIT_PREFERENCE_LIMIT,
                RecommendationPolicy.OUTFIT_PREFERENCE_LIMIT);

        if (nextOutfitScore == currentOutfitScore) {
            return false;
        }

        // 같은 스타일이나 색상이 한 코디에 여러 번 포함되어도 한 번만 반영한다.
        addUniqueAttributeScores("style", getItems(outfit), change);
        addUniqueAttributeScores("color", getItems(outfit), change);
        addUniqueAttributeScores("fit", getItems(outfit), change);
        addUniqueAttributeScores("material", getItems(outfit), change);

        for (ClothingItem item : getItems(outfit)) {
            addBoundedScore(itemKey(item), change, RecommendationPolicy.ITEM_PREFERENCE_LIMIT);
        }

        addBoundedScore(
                pairKey("topBottom", outfit.getTop(), outfit.getBottom()),
                change,
                RecommendationPolicy.PAIR_PREFERENCE_LIMIT);
        addBoundedScore(
                pairKey("bottomShoes", outfit.getBottom(), outfit.getShoes()),
                change,
                RecommendationPolicy.PAIR_PREFERENCE_LIMIT);

        scores.put(exactOutfitKey, nextOutfitScore);
        save();
        return true;
    }

    private void addUniqueAttributeScores(
            String type,
            List<ClothingItem> items,
            int change) {

        Set<String> uniqueValues = new HashSet<>();
        for (ClothingItem item : items) {
            String rawValue = getAttributeValue(type, item);
            uniqueValues.addAll(splitValues(rawValue));
        }

        for (String value : uniqueValues) {
            addBoundedScore(makeKey(type, value), change, RecommendationPolicy.ATTRIBUTE_PREFERENCE_LIMIT);
        }
    }

    private String getAttributeValue(String type, ClothingItem item) {
        if ("style".equals(type)) return item.getStyle();
        if ("color".equals(type)) return item.getColor();
        if ("fit".equals(type)) return item.getFit();
        if ("material".equals(type)) return item.getMaterial();
        return "";
    }

    private List<ClothingItem> getItems(OutfitRecommendation outfit) {
        List<ClothingItem> items = new ArrayList<>();
        if (outfit.getTop() != null) items.add(outfit.getTop());
        if (outfit.getBottom() != null) items.add(outfit.getBottom());
        if (outfit.getShoes() != null) items.add(outfit.getShoes());
        if (outfit.getHat() != null) items.add(outfit.getHat());
        return items;
    }

    private void addBoundedScore(String key, int change, int limit) {
        int next = clamp(scores.getOrDefault(key, 0) + change, -limit, limit);
        scores.put(key, next);
    }

    private int getScore(String type, String rawValue) {
        int total = 0;
        for (String value : splitValues(rawValue)) {
            total += scores.getOrDefault(makeKey(type, value), 0);
        }
        return total;
    }

    private List<String> splitValues(String rawValue) {
        List<String> values = new ArrayList<>();
        if (rawValue == null) return values;

        String[] parts = rawValue.split("\\s*/\\s*");
        for (String part : parts) {
            String value = part.trim();
            if (!value.isEmpty()
                    && !"정보 없음".equals(value)
                    && !ClothingConstants.FIT_NOT_APPLICABLE.equals(value)) {
                values.add(value);
            }
        }
        return values;
    }

    private String itemKey(ClothingItem item) {
        return "item." + encode(stableItemId(item));
    }

    private String pairKey(String pairType, ClothingItem first, ClothingItem second) {
        return "pair." + pairType + "."
                + encode(stableItemId(first) + "|" + stableItemId(second));
    }

    private String outfitKey(ClothingItem top, ClothingItem bottom, ClothingItem shoes) {
        return "outfit."
                + encode(stableItemId(top)
                + "|" + stableItemId(bottom)
                + "|" + stableItemId(shoes));
    }

    private String stableItemId(ClothingItem item) {
        if (item == null) return "null";
        String imagePath = safe(item.getImagePath());
        if (!imagePath.isEmpty()) return imagePath;
        return safe(item.getCategory()) + "|" + safe(item.getName());
    }

    private String encode(String value) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String makeKey(String type, String value) {
        return type + "." + value.trim();
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private void load() {
        File file = SafeFileStorage.findReadableFile(preferenceFile);
        if (!file.exists()) return;

        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
            for (String key : properties.stringPropertyNames()) {
                try {
                    scores.put(key, Integer.parseInt(properties.getProperty(key)));
                } catch (NumberFormatException ignored) {
                    AppLogger.error("사용자 선호도 값 무시: " + key);
                }
            }
        } catch (IOException e) {
            AppLogger.error("사용자 선호도 불러오기 실패: " + e.getMessage());
        }
    }

    private void save() {
        Properties properties = new Properties();
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            properties.setProperty(entry.getKey(), String.valueOf(entry.getValue()));
        }

        try {
            SafeFileStorage.writePropertiesAtomically(
                    preferenceFile,
                    properties,
                    "MyFitStyle user preference scores");
        } catch (IOException e) {
            AppLogger.error("사용자 선호도 저장 실패: " + e.getMessage());
        }
    }
}
