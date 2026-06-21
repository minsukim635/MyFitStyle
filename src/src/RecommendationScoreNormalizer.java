import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 추천 엔진의 원점수를 사용자가 이해하기 쉬운 적합도 값으로 변환한다.
 */
public final class RecommendationScoreNormalizer {
    private static final int MIN_RANK_GAP = 2;

    private RecommendationScoreNormalizer() {
    }

    /**
     * 단일 추천 결과 등에 사용하는 절대 적합도 변환이다.
     */
    public static int toSuitability(int rawScore) {
        double converted = RecommendationPolicy.SCORE_DISPLAY_BASE
                + rawScore * RecommendationPolicy.SCORE_DISPLAY_MULTIPLIER;

        int rounded = (int) Math.round(converted);
        return Math.max(
                RecommendationPolicy.SCORE_DISPLAY_MIN,
                Math.min(RecommendationPolicy.SCORE_DISPLAY_MAX, rounded));
    }

    /**
     * 이미 추천 순서대로 정렬된 TOP N 결과를 화면에 표시할 적합도로 변환한다.
     * 절대 적합도를 기본으로 사용하되, 상한에 여러 결과가 함께 걸리는 경우에도
     * 순위별 차이가 보이도록 최소 간격을 보장한다.
     */
    public static List<Integer> toRankedSuitabilities(List<OutfitRecommendation> outfits) {
        if (outfits == null || outfits.isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> result = new ArrayList<>();
        int previous = Integer.MAX_VALUE;

        for (OutfitRecommendation outfit : outfits) {
            int rawDisplay = toSuitability(outfit.getScore());
            int display = result.isEmpty()
                    ? rawDisplay
                    : Math.min(rawDisplay, previous - MIN_RANK_GAP);

            display = Math.max(RecommendationPolicy.SCORE_DISPLAY_MIN, display);
            result.add(display);
            previous = display;
        }

        return result;
    }
}
