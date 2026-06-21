import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KmaRecommendationResult {
    private RegionInfo regionInfo;
    private KmaWeatherInfo weatherInfo;
    private List<OutfitRecommendation> outfitRecommendations;

    public KmaRecommendationResult(
            RegionInfo regionInfo,
            KmaWeatherInfo weatherInfo,
            List<OutfitRecommendation> outfitRecommendations) {
        this.regionInfo = regionInfo;
        this.weatherInfo = weatherInfo;
        this.outfitRecommendations = new ArrayList<>(outfitRecommendations);
    }

    public KmaRecommendationResult(
            RegionInfo regionInfo,
            KmaWeatherInfo weatherInfo,
            OutfitRecommendation outfitRecommendation) {
        this(regionInfo, weatherInfo,
                outfitRecommendation == null
                        ? Collections.emptyList()
                        : Collections.singletonList(outfitRecommendation));
    }

    public RegionInfo getRegionInfo() { return regionInfo; }
    public KmaWeatherInfo getWeatherInfo() { return weatherInfo; }

    public List<OutfitRecommendation> getOutfitRecommendations() {
        return new ArrayList<>(outfitRecommendations);
    }

    public OutfitRecommendation getOutfitRecommendation() {
        return outfitRecommendations.isEmpty() ? null : outfitRecommendations.get(0);
    }
}
