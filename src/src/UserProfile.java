public class UserProfile {
    private double height;
    private double weight;
    private String personalColor;
    private String preferredStyle;

    public UserProfile(
            double height,
            double weight,
            String personalColor,
            String preferredStyle) {
        this.height = height;
        this.weight = weight;
        this.personalColor = personalColor;
        this.preferredStyle = preferredStyle;
    }

    public double getHeight() {
        return height;
    }

    public double getWeight() {
        return weight;
    }

    public String getPersonalColor() {
        return personalColor;
    }

    public String getPreferredStyle() {
        return preferredStyle;
    }

    public double calculateBMI() {
        double heightInMeters = height / 100.0;
        return weight / (heightInMeters * heightInMeters);
    }

    public String getBodyType() {
        double bmi = calculateBMI();

        if (bmi < 18.5) {
            return "Slim";
        } else if (bmi < 23.0) {
            return "Normal";
        } else {
            return "Chubby";
        }
    }

    @Override
    public String toString() {
        return "Height: " + height
                + " cm, Weight: " + weight
                + " kg, Personal Color: " + personalColor
                + ", Preferred Style: " + preferredStyle;
    }
}
