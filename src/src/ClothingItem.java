public class ClothingItem {
    private String name;
    private String category;
    private String color;
    private String thickness;
    private String style;
    private String imagePath;
    private String seasons;
    private String material;
    private String fit;
    private boolean waterproof;
    private boolean customItem;

    public ClothingItem(
            String name,
            String category,
            String color,
            String thickness,
            String style,
            String imagePath) {
        this(
                name,
                category,
                color,
                thickness,
                style,
                imagePath,
                ClothingConstants.SEASON_ALL,
                ClothingConstants.MATERIAL_OTHER,
                ClothingConstants.FIT_NOT_APPLICABLE,
                false,
                false);
    }

    public ClothingItem(
            String name,
            String category,
            String color,
            String thickness,
            String style,
            String imagePath,
            String seasons,
            String material,
            String fit,
            boolean waterproof,
            boolean customItem) {
        this.name = name;
        this.category = category;
        this.color = color;
        this.thickness = thickness;
        this.style = style;
        this.imagePath = imagePath;
        this.seasons = seasons;
        this.material = material;
        this.fit = fit;
        this.waterproof = waterproof;
        this.customItem = customItem;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getColor() {
        return color;
    }

    public String getThickness() {
        return thickness;
    }

    public String getStyle() {
        return style;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getSeasons() {
        return seasons;
    }

    public String getMaterial() {
        return material;
    }

    public String getFit() {
        return fit;
    }

    public boolean isWaterproof() {
        return waterproof;
    }

    public boolean isCustomItem() {
        return customItem;
    }

    @Override
    public String toString() {
        return name
                + " / " + category
                + " / " + color
                + " / " + thickness
                + " / " + style;
    }
}
