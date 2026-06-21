/**
 * 추천 알고리즘의 가중치와 기준값을 한곳에서 관리한다.
 * 값의 의미를 명확히 하고 실험에 따른 조정을 쉽게 하기 위한 설정 클래스다.
 */
public final class RecommendationPolicy {
    private RecommendationPolicy() {
    }

    public static final int TOP_RESULT_COUNT = 3;
    public static final int DIVERSITY_POOL_SIZE = 60;
    public static final int MAX_RECENT_OUTFITS = 8;

    public static final int PREFERRED_STYLE_BONUS = 7;
    public static final int PERSONAL_COLOR_BONUS = 4;
    public static final int SHARED_STYLE_BONUS = 3;

    public static final int SAME_TOP_TOP3_PENALTY = 12;
    public static final int SAME_BOTTOM_TOP3_PENALTY = 12;
    public static final int SAME_SHOES_TOP3_PENALTY = 16;
    public static final int SAME_OUTFIT_TOP3_PENALTY = 1000;

    public static final int RECENT_SAME_OUTFIT_BASE_PENALTY = 35;
    public static final int RECENT_SAME_ITEM_BASE_PENALTY = 4;
    public static final int RECENT_SAME_SHOES_BASE_PENALTY = 8;

    public static final int SEASON_ALL_YEAR_SCORE = 3;
    public static final int SEASON_MATCH_SCORE = 5;
    public static final int SEASON_MISMATCH_SCORE = -5;

    public static final int COLOR_SAME_SCORE = 2;
    public static final int COLOR_NEUTRAL_SCORE = 3;
    public static final int COLOR_COMPLEMENTARY_SCORE = 2;

    public static final int STREET_OVERSIZE_WIDE_SCORE = 5;
    public static final int STREET_OVERSIZE_TAPERED_SCORE = 3;
    public static final int FORMAL_BALANCED_FIT_SCORE = 5;
    public static final int FORMAL_OVERSIZE_WIDE_PENALTY = -2;
    public static final int SPORTY_FIT_SCORE = 3;

    public static final int HAT_MINIMUM_SCORE = 14;
    public static final double HAT_SELECTION_PROBABILITY = 0.35;

    // 사용자 피드백 학습 점수 제한
    public static final int ATTRIBUTE_PREFERENCE_LIMIT = 5;
    public static final int ITEM_PREFERENCE_LIMIT = 6;
    public static final int PAIR_PREFERENCE_LIMIT = 5;
    public static final int OUTFIT_PREFERENCE_LIMIT = 3;
    public static final int COMBINATION_PREFERENCE_LIMIT = 12;

    // 추천 엔진 원점수를 사용자용 적합도로 표시하기 위한 보정 기준
    // 최고점이 쉽게 100%에 포화되지 않도록 선형 보정 후 30~97% 범위로 제한한다.
    public static final double SCORE_DISPLAY_BASE = 35.0;
    public static final double SCORE_DISPLAY_MULTIPLIER = 0.65;
    public static final int SCORE_DISPLAY_MIN = 30;
    public static final int SCORE_DISPLAY_MAX = 97;
}
