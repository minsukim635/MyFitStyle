public class OutfitRecommendation {
    private ClothingItem top;
    private ClothingItem bottom;
    private ClothingItem shoes;
    private ClothingItem hat;
    private String reason;
    private int score;

    public OutfitRecommendation(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes,
            ClothingItem hat,
            String reason,
            int score) {
        this.top = top;
        this.bottom = bottom;
        this.shoes = shoes;
        this.hat = hat;
        this.reason = reason;
        this.score = score;
    }

    public OutfitRecommendation(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes,
            ClothingItem hat,
            String reason) {
        this(top, bottom, shoes, hat, reason, 0);
    }

    public OutfitRecommendation(
            ClothingItem top,
            ClothingItem bottom,
            ClothingItem shoes,
            String reason) {
        this(top, bottom, shoes, null, reason, 0);
    }

    public ClothingItem getTop() { return top; }
    public ClothingItem getBottom() { return bottom; }
    public ClothingItem getShoes() { return shoes; }
    public ClothingItem getHat() { return hat; }
    public String getReason() { return reason; }
    public int getScore() { return score; }

    public int getSuitabilityScore() {
        return RecommendationScoreNormalizer.toSuitability(score);
    }

    public boolean isComplete() {
        return top != null && bottom != null && shoes != null;
    }

    public String getResultText() {
        if (!isComplete()) {
            return "옷장에 상의, 하의, 신발이 모두 필요합니다.";
        }

        StringBuilder result = new StringBuilder();
        result.append("오늘의 추천 코디\n\n")
                .append("상의: ").append(top.getName()).append("\n")
                .append("하의: ").append(bottom.getName()).append("\n")
                .append("신발: ").append(shoes.getName()).append("\n");

        if (hat != null) {
            result.append("모자: ").append(hat.getName()).append("\n");
        }

        result.append("추천 적합도: ").append(getSuitabilityScore()).append("%\n")
                .append("\n추천 이유:\n").append(reason);
        return result.toString();
    }
}
