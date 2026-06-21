import java.time.Month;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Random;

public class RecommendationEngine {
    private final Random random = new Random();
    private final UserPreferenceManager preferenceManager;
    private final Deque<OutfitCandidate> recentOutfits = new ArrayDeque<>();

    public RecommendationEngine() {
        this(new UserPreferenceManager());
    }

    public RecommendationEngine(UserPreferenceManager preferenceManager) {
        this.preferenceManager = preferenceManager;
    }

    public OutfitRecommendation recommend(
            Closet closet,
            UserProfile userProfile,
            double temperature) {
        List<OutfitRecommendation> results = recommendTop3(closet, userProfile, temperature);
        return results.isEmpty() ? new OutfitRecommendation(
                null, null, null, null,
                "추천에 필요한 상의, 하의, 신발이 부족합니다.", 0)
                : results.get(0);
    }

    public List<OutfitRecommendation> recommendTop3(
            Closet closet,
            UserProfile userProfile,
            double temperature) {

        ArrayList<ClothingItem> tops = closet.getClothesByCategory(ClothingConstants.CATEGORY_TOP);
        ArrayList<ClothingItem> bottoms = closet.getClothesByCategory(ClothingConstants.CATEGORY_BOTTOM);
        ArrayList<ClothingItem> shoesList = closet.getClothesByCategory(ClothingConstants.CATEGORY_SHOES);
        ArrayList<ClothingItem> hats = closet.getClothesByCategory(ClothingConstants.CATEGORY_HAT);

        List<OutfitRecommendation> results = new ArrayList<>();
        if (tops.isEmpty() || bottoms.isEmpty() || shoesList.isEmpty()) {
            return results;
        }

        List<OutfitCandidate> candidates = new ArrayList<>();
        for (ClothingItem top : tops) {
            for (ClothingItem bottom : bottoms) {
                for (ClothingItem shoes : shoesList) {
                    int score = calculateItemScore(top, userProfile, temperature)
                            + calculateItemScore(bottom, userProfile, temperature)
                            + calculateItemScore(shoes, userProfile, temperature)
                            + calculateCombinationScore(top, bottom, shoes, userProfile)
                            + getRecentHistoryScore(top, bottom, shoes);
                    candidates.add(new OutfitCandidate(top, bottom, shoes, score));
                }
            }
        }

        candidates.sort(Comparator.comparingInt(OutfitCandidate::getScore).reversed());
        List<OutfitCandidate> selectedCandidates = selectDiversifiedTop3(candidates);

        // 다양성 보정으로 TOP 3 후보를 먼저 고른 뒤, 화면의 1·2·3위는
        // 실제 추천 원점수(따라서 정규화된 적합도) 기준으로 다시 정렬한다.
        // 이렇게 해야 1위의 적합도 %가 2·3위보다 낮게 표시되는 혼란이 없다.
        selectedCandidates.sort(
                Comparator.comparingInt(OutfitCandidate::getScore).reversed());

        for (OutfitCandidate selected : selectedCandidates) {
            rememberRecommendation(selected);
            ClothingItem hat = findOptionalHat(hats, selected, userProfile, temperature);
            String reason = makeReason(userProfile, temperature, selected, hat);
            results.add(new OutfitRecommendation(
                    selected.getTop(),
                    selected.getBottom(),
                    selected.getShoes(),
                    hat,
                    reason,
                    selected.getScore()));
        }
        return results;
    }

    private List<OutfitCandidate> selectDiversifiedTop3(List<OutfitCandidate> candidates) {
        List<OutfitCandidate> selected = new ArrayList<>();
        List<OutfitCandidate> pool = new ArrayList<>(
                candidates.subList(0, Math.min(RecommendationPolicy.DIVERSITY_POOL_SIZE, candidates.size())));

        while (selected.size() < RecommendationPolicy.TOP_RESULT_COUNT && !pool.isEmpty()) {
            OutfitCandidate best = null;
            int bestAdjustedScore = Integer.MIN_VALUE;

            for (OutfitCandidate candidate : pool) {
                int adjusted = candidate.getScore();
                for (OutfitCandidate previous : selected) {
                    if (sameItem(candidate.getTop(), previous.getTop())) adjusted -= RecommendationPolicy.SAME_TOP_TOP3_PENALTY;
                    if (sameItem(candidate.getBottom(), previous.getBottom())) adjusted -= RecommendationPolicy.SAME_BOTTOM_TOP3_PENALTY;
                    if (sameItem(candidate.getShoes(), previous.getShoes())) adjusted -= RecommendationPolicy.SAME_SHOES_TOP3_PENALTY;
                    if (sameItem(candidate.getTop(), previous.getTop())
                            && sameItem(candidate.getBottom(), previous.getBottom())
                            && sameItem(candidate.getShoes(), previous.getShoes())) {
                        adjusted -= RecommendationPolicy.SAME_OUTFIT_TOP3_PENALTY;
                    }
                }

                if (adjusted > bestAdjustedScore) {
                    bestAdjustedScore = adjusted;
                    best = candidate;
                }
            }

            if (best == null) break;
            selected.add(best);
            pool.remove(best);
        }
        return selected;
    }

    private int getRecentHistoryScore(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes) {

        int score = 0;
        int position = 0;

        for (OutfitCandidate recent : recentOutfits) {
            int strength = Math.max(1, RecommendationPolicy.MAX_RECENT_OUTFITS - position);

            if (sameItem(top, recent.getTop())
                    && sameItem(bottom, recent.getBottom())
                    && sameItem(shoes, recent.getShoes())) {
                score -= RecommendationPolicy.RECENT_SAME_OUTFIT_BASE_PENALTY + strength * 2;
            }

            if (sameItem(top, recent.getTop())) {
                score -= RecommendationPolicy.RECENT_SAME_ITEM_BASE_PENALTY + strength;
            }

            if (sameItem(bottom, recent.getBottom())) {
                score -= RecommendationPolicy.RECENT_SAME_ITEM_BASE_PENALTY + strength;
            }

            // 신발 반복이 눈에 가장 잘 띄므로 상의·하의보다 강하게 감점한다.
            if (sameItem(shoes, recent.getShoes())) {
                score -= RecommendationPolicy.RECENT_SAME_SHOES_BASE_PENALTY + strength * 2;
            }

            position++;
        }

        return score;
    }

    private void rememberRecommendation(OutfitCandidate selected) {
        recentOutfits.addFirst(selected);

        while (recentOutfits.size() > RecommendationPolicy.MAX_RECENT_OUTFITS) {
            recentOutfits.removeLast();
        }
    }

    private boolean sameItem(ClothingItem first, ClothingItem second) {
        if (first == null || second == null) return false;

        String firstPath = safe(first.getImagePath());
        String secondPath = safe(second.getImagePath());

        if (!firstPath.isEmpty() && firstPath.equals(secondPath)) {
            return true;
        }

        return safe(first.getName()).equals(safe(second.getName()))
                && safe(first.getCategory()).equals(safe(second.getCategory()));
    }

    private int calculateItemScore(
            ClothingItem item,
            UserProfile userProfile,
            double temperature) {

        int score = 0;
        score += getThicknessScore(item, temperature);
        score += getSeasonScore(item);
        score += getMaterialScore(item, temperature);

        if (isMatchingStyle(item.getStyle(), userProfile.getPreferredStyle())) {
            score += RecommendationPolicy.PREFERRED_STYLE_BONUS;
        }

        if (isSuitableColor(item.getColor(), userProfile.getPersonalColor())) {
            score += RecommendationPolicy.PERSONAL_COLOR_BONUS;
        }

        score += getBodyTypeFitScore(item, userProfile);
        score += preferenceManager.getItemPreferenceScore(item);
        return score;
    }

    private int getThicknessScore(ClothingItem item, double temperature) {
        String thickness = safe(item.getThickness());

        if (temperature >= 28) {
            if (ClothingConstants.THICKNESS_THIN.equals(thickness)) return 8;
            if (ClothingConstants.THICKNESS_MEDIUM.equals(thickness)) return item.getCategory().equals(ClothingConstants.CATEGORY_BOTTOM) ? 3 : 1;
            return -10;
        }

        if (temperature >= 20) {
            if (ClothingConstants.THICKNESS_THIN.equals(thickness)) return 7;
            if (ClothingConstants.THICKNESS_MEDIUM.equals(thickness)) return 6;
            if (ClothingConstants.THICKNESS_THICK.equals(thickness)) return -2;
            return -8;
        }

        if (temperature >= 10) {
            if (ClothingConstants.THICKNESS_MEDIUM.equals(thickness)) return 7;
            if (ClothingConstants.THICKNESS_THICK.equals(thickness)) return 6;
            if (ClothingConstants.THICKNESS_THIN.equals(thickness)) return 1;
            return 3;
        }

        if (ClothingConstants.THICKNESS_VERY_THICK.equals(thickness)) return 8;
        if (ClothingConstants.THICKNESS_THICK.equals(thickness)) return 7;
        if (ClothingConstants.THICKNESS_MEDIUM.equals(thickness)) return 1;
        return -10;
    }

    private int getSeasonScore(ClothingItem item) {
        String seasons = safe(item.getSeasons());

        if (seasons.isEmpty() || "정보 없음".equals(seasons) || ClothingConstants.SEASON_ALL.equals(seasons)) {
            return RecommendationPolicy.SEASON_ALL_YEAR_SCORE;
        }

        String currentSeason = getCurrentSeason();
        return seasons.contains(currentSeason)
                ? RecommendationPolicy.SEASON_MATCH_SCORE
                : RecommendationPolicy.SEASON_MISMATCH_SCORE;
    }

    private String getCurrentSeason() {
        int month = Month.from(java.time.LocalDate.now()).getValue();

        if (month >= 3 && month <= 5) return ClothingConstants.SEASON_SPRING;
        if (month >= 6 && month <= 8) return ClothingConstants.SEASON_SUMMER;
        if (month >= 9 && month <= 11) return ClothingConstants.SEASON_AUTUMN;
        return ClothingConstants.SEASON_WINTER;
    }

    private int getMaterialScore(ClothingItem item, double temperature) {
        String material = safe(item.getMaterial());

        if (temperature >= 28) {
            if (containsAny(material, ClothingConstants.MATERIAL_LINEN, ClothingConstants.MATERIAL_MESH, ClothingConstants.MATERIAL_COTTON, ClothingConstants.MATERIAL_RAFFIA, "캔버스")) return 4;
            if (containsAny(material, ClothingConstants.MATERIAL_WOOL, ClothingConstants.MATERIAL_KNIT, ClothingConstants.MATERIAL_LEATHER, ClothingConstants.MATERIAL_SUEDE, ClothingConstants.MATERIAL_CORDUROY)) return -5;
        } else if (temperature < 10) {
            if (containsAny(material, ClothingConstants.MATERIAL_WOOL, ClothingConstants.MATERIAL_KNIT, ClothingConstants.MATERIAL_LEATHER, ClothingConstants.MATERIAL_SUEDE, ClothingConstants.MATERIAL_CORDUROY)) return 4;
            if (containsAny(material, ClothingConstants.MATERIAL_LINEN, ClothingConstants.MATERIAL_MESH, ClothingConstants.MATERIAL_RAFFIA)) return -4;
        }

        return 1;
    }

    private int getBodyTypeFitScore(ClothingItem item, UserProfile profile) {
        String fit = safe(item.getFit());
        String bodyType = profile.getBodyType();

        if (ClothingConstants.FIT_NOT_APPLICABLE.equals(fit)) return 0;

        if ("Slim".equals(bodyType)) {
            if (containsAny(fit, ClothingConstants.FIT_OVERSIZED, ClothingConstants.FIT_WIDE, ClothingConstants.FIT_REGULAR)) return 2;
            if (ClothingConstants.FIT_SLIM.equals(fit)) return -1;
        } else if ("Chubby".equals(bodyType)) {
            if (containsAny(fit, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_OVERSIZED, ClothingConstants.FIT_TAPERED)) return 2;
            if (ClothingConstants.FIT_SLIM.equals(fit)) return -2;
        } else {
            if (containsAny(fit, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_TAPERED, ClothingConstants.FIT_WIDE)) return 2;
        }

        return 0;
    }

    private int calculateCombinationScore(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes,
            UserProfile profile) {

        int score = 0;
        String preferredStyle = safe(profile.getPreferredStyle());

        score += sharedStyleScore(top, bottom);
        score += sharedStyleScore(top, shoes);
        score += sharedStyleScore(bottom, shoes);
        score += getFitHarmonyScore(top, bottom, preferredStyle);
        score += getColorHarmonyScore(top.getColor(), bottom.getColor());
        score += getColorHarmonyScore(bottom.getColor(), shoes.getColor());
        score += preferenceManager.getCombinationPreferenceScore(top, bottom, shoes);

        return score;
    }

    private int sharedStyleScore(ClothingItem first, ClothingItem second) {
        String[] firstStyles = safe(first.getStyle()).split("\\s*/\\s*");
        String secondStyle = safe(second.getStyle());

        for (String style : firstStyles) {
            if (!style.isEmpty() && secondStyle.contains(style)) {
                return RecommendationPolicy.SHARED_STYLE_BONUS;
            }
        }

        return 0;
    }

    private int getFitHarmonyScore(
            ClothingItem top,
            ClothingItem bottom,
            String preferredStyle) {

        String topFit = safe(top.getFit());
        String bottomFit = safe(bottom.getFit());

        if (containsAny(preferredStyle, ClothingConstants.STYLE_STREET, ClothingConstants.STYLE_CASUAL)) {
            if (ClothingConstants.FIT_OVERSIZED.equals(topFit) && ClothingConstants.FIT_WIDE.equals(bottomFit)) return RecommendationPolicy.STREET_OVERSIZE_WIDE_SCORE;
            if (ClothingConstants.FIT_OVERSIZED.equals(topFit) && ClothingConstants.FIT_TAPERED.equals(bottomFit)) return RecommendationPolicy.STREET_OVERSIZE_TAPERED_SCORE;
        }

        if (containsAny(preferredStyle, ClothingConstants.STYLE_MINIMAL, ClothingConstants.STYLE_DANDY, ClothingConstants.STYLE_FORMAL)) {
            if (containsAny(topFit, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_SLIM)
                    && containsAny(bottomFit, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_TAPERED)) return RecommendationPolicy.FORMAL_BALANCED_FIT_SCORE;
            if (ClothingConstants.FIT_OVERSIZED.equals(topFit) && ClothingConstants.FIT_WIDE.equals(bottomFit)) return RecommendationPolicy.FORMAL_OVERSIZE_WIDE_PENALTY;
        }

        if (ClothingConstants.STYLE_SPORTY.equals(preferredStyle)
                && containsAny(bottomFit, ClothingConstants.FIT_REGULAR, ClothingConstants.FIT_TAPERED, ClothingConstants.FIT_WIDE)) {
            return RecommendationPolicy.SPORTY_FIT_SCORE;
        }

        return 0;
    }

    private int getColorHarmonyScore(String firstColor, String secondColor) {
        String first = normalizeColor(firstColor);
        String second = normalizeColor(secondColor);

        if (first.equals(second)) return RecommendationPolicy.COLOR_SAME_SCORE;
        if (isNeutral(first) || isNeutral(second)) return RecommendationPolicy.COLOR_NEUTRAL_SCORE;

        if ((containsAny(first, "네이비", "블루", "연청", "중청")
                && containsAny(second, "베이지", "아이보리", "브라운", "카키"))
                || (containsAny(second, "네이비", "블루", "연청", "중청")
                && containsAny(first, "베이지", "아이보리", "브라운", "카키"))) {
            return RecommendationPolicy.COLOR_COMPLEMENTARY_SCORE;
        }

        return 0;
    }

    private boolean isNeutral(String color) {
        return containsAny(color,
                "검정", "블랙", "흰색", "화이트", "회색", "그레이",
                "차콜", "아이보리", "크림", "베이지", "네이비");
    }

    private String normalizeColor(String color) {
        return safe(color).replace(" ", "");
    }

    private ClothingItem findOptionalHat(
            List<ClothingItem> hats,
            OutfitCandidate outfit,
            UserProfile profile,
            double temperature) {

        if (hats.isEmpty()) return null;

        String preferredStyle = safe(profile.getPreferredStyle());
        if (!containsAny(preferredStyle, ClothingConstants.STYLE_CASUAL, ClothingConstants.STYLE_STREET, ClothingConstants.STYLE_SPORTY)) return null;

        ClothingItem bestHat = null;
        int bestScore = Integer.MIN_VALUE;

        for (ClothingItem hat : hats) {
            int score = calculateItemScore(hat, profile, temperature)
                    + getColorHarmonyScore(hat.getColor(), outfit.getTop().getColor())
                    + sharedStyleScore(hat, outfit.getTop());

            if (score > bestScore) {
                bestScore = score;
                bestHat = hat;
            }
        }

        return bestScore >= RecommendationPolicy.HAT_MINIMUM_SCORE
                && random.nextDouble() < RecommendationPolicy.HAT_SELECTION_PROBABILITY
                ? bestHat
                : null;
    }

    private boolean isMatchingStyle(String itemStyle, String preferredStyle) {
        return !safe(itemStyle).isEmpty()
                && !safe(preferredStyle).isEmpty()
                && itemStyle.contains(preferredStyle);
    }

    private boolean isSuitableColor(String color, String personalColor) {
        if (safe(color).isEmpty() || safe(personalColor).isEmpty()) return false;

        if (personalColor.equals("봄 웜톤")) {
            return containsAny(color, "베이지", "아이보리", "크림", "브라운", "오렌지", "카키", "올리브", "흰색");
        }
        if (personalColor.equals("여름 쿨톤")) {
            return containsAny(color, "흰색", "회색", "그레이", "하늘색", "파랑", "블루", "연청", "중청", "네이비", "실버");
        }
        if (personalColor.equals("가을 웜톤")) {
            return containsAny(color, "브라운", "베이지", "카키", "올리브", "아이보리", "크림", "버건디", "오렌지");
        }
        if (personalColor.equals("겨울 쿨톤")) {
            return containsAny(color, "검정", "블랙", "흰색", "네이비", "회색", "그레이", "차콜", "실버", "보라", "레드");
        }

        return true;
    }

    private String makeReason(
            UserProfile profile,
            double temperature,
            OutfitCandidate outfit,
            ClothingItem hat) {

        StringBuilder reason = new StringBuilder();
        reason.append("현재 ")
                .append(temperature)
                .append("°C와 ")
                .append(getCurrentSeason())
                .append(" 계절에 맞는 두께·계절·소재를 우선 평가했습니다.\n");

        reason.append(profile.getPreferredStyle())
                .append(" 스타일 일치도와 상의·하의·신발의 스타일 조화를 반영했습니다.\n");

        reason.append(profile.getPersonalColor())
                .append("에 어울리는 색상과 아이템 간 색상 조화를 고려했습니다.\n");

        reason.append("체형(")
                .append(profile.getBodyType())
                .append(")에 맞는 핏과 상·하의 실루엣 조합을 함께 평가했습니다.\n");

        reason.append("좋아요·별로예요로 저장된 취향 점수도 함께 반영했습니다.\n");
        reason.append("최근 추천과 같은 옷, 특히 같은 신발이 반복되지 않도록 다양성 점수를 반영했습니다.\n");

        if (hat != null) {
            reason.append("\n모자는 스타일과 색상 조화가 좋아 선택적으로 추가했습니다.");
        } else {
            reason.append("\n모자는 필수 아이템이 아니므로 이번 조합에서는 제외했습니다.");
        }

        return reason.toString();
    }

    private boolean containsAny(String value, String... words) {
        String safeValue = safe(value);
        for (String word : words) {
            if (safeValue.contains(word)) return true;
        }
        return false;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private static class OutfitCandidate {
        private final ClothingItem top;
        private final ClothingItem bottom;
        private final ClothingItem shoes;
        private final int score;

        OutfitCandidate(
                ClothingItem top,
                ClothingItem bottom,
                ClothingItem shoes,
                int score) {
            this.top = top;
            this.bottom = bottom;
            this.shoes = shoes;
            this.score = score;
        }

        ClothingItem getTop() {
            return top;
        }

        ClothingItem getBottom() {
            return bottom;
        }

        ClothingItem getShoes() {
            return shoes;
        }

        int getScore() {
            return score;
        }
    }
}
