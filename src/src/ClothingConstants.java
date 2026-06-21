public final class ClothingConstants {
    private ClothingConstants() {
    }

    public static final String CATEGORY_TOP = "상의";
    public static final String CATEGORY_BOTTOM = "하의";
    public static final String CATEGORY_SHOES = "신발";
    public static final String CATEGORY_HAT = "모자";

    public static final String THICKNESS_THIN = "얇음";
    public static final String THICKNESS_MEDIUM = "중간";
    public static final String THICKNESS_THICK = "두꺼움";
    public static final String THICKNESS_VERY_THICK = "매우 두꺼움";

    public static final String SEASON_SPRING = "봄";
    public static final String SEASON_SUMMER = "여름";
    public static final String SEASON_AUTUMN = "가을";
    public static final String SEASON_WINTER = "겨울";
    public static final String SEASON_ALL = "사계절";

    public static final String STYLE_CASUAL = "캐주얼";
    public static final String STYLE_MINIMAL = "미니멀";
    public static final String STYLE_DANDY = "댄디";
    public static final String STYLE_STREET = "스트릿";
    public static final String STYLE_SPORTY = "스포티";
    public static final String STYLE_FORMAL = "포멀";

    public static final String MATERIAL_COTTON = "면";
    public static final String MATERIAL_DENIM = "데님";
    public static final String MATERIAL_LINEN = "린넨";
    public static final String MATERIAL_KNIT = "니트";
    public static final String MATERIAL_WOOL = "울";
    public static final String MATERIAL_NYLON = "나일론";
    public static final String MATERIAL_POLYESTER = "폴리에스터";
    public static final String MATERIAL_LEATHER = "가죽";
    public static final String MATERIAL_SUEDE = "스웨이드";
    public static final String MATERIAL_MESH = "메시";
    public static final String MATERIAL_CORDUROY = "코듀로이";
    public static final String MATERIAL_RAFFIA = "라피아";
    public static final String MATERIAL_OTHER = "기타";

    public static final String FIT_SLIM = "슬림";
    public static final String FIT_REGULAR = "레귤러";
    public static final String FIT_OVERSIZED = "오버핏";
    public static final String FIT_WIDE = "와이드";
    public static final String FIT_CROPPED = "크롭";
    public static final String FIT_TAPERED = "테이퍼드";
    public static final String FIT_NOT_APPLICABLE = "해당 없음";

    public static final String[] CATEGORIES = {
            CATEGORY_TOP, CATEGORY_BOTTOM, CATEGORY_SHOES, CATEGORY_HAT
    };

    public static final String[] THICKNESSES = {
            THICKNESS_THIN, THICKNESS_MEDIUM, THICKNESS_THICK, THICKNESS_VERY_THICK
    };

    public static final String[] STYLES = {
            STYLE_CASUAL, STYLE_MINIMAL, STYLE_DANDY,
            STYLE_STREET, STYLE_SPORTY, STYLE_FORMAL
    };

    public static final String[] MATERIALS = {
            MATERIAL_COTTON, MATERIAL_DENIM, MATERIAL_LINEN, MATERIAL_KNIT,
            MATERIAL_WOOL, MATERIAL_NYLON, MATERIAL_POLYESTER, MATERIAL_LEATHER,
            MATERIAL_SUEDE, MATERIAL_MESH, MATERIAL_CORDUROY, MATERIAL_RAFFIA,
            MATERIAL_OTHER
    };

    public static final String[] FITS = {
            FIT_SLIM, FIT_REGULAR, FIT_OVERSIZED, FIT_WIDE,
            FIT_CROPPED, FIT_TAPERED, FIT_NOT_APPLICABLE
    };
}
