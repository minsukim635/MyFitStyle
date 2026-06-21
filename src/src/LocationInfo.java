public class LocationInfo {
    private String name;
    private String country;
    private String admin1;
    private double latitude;
    private double longitude;

    public LocationInfo(
            String name,
            String country,
            String admin1,
            double latitude,
            double longitude) {
        this.name = name;
        this.country = country;
        this.admin1 = admin1;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public String getAdmin1() {
        return admin1;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return name
                + ", " + admin1
                + ", " + country
                + " (" + latitude
                + ", " + longitude + ")";
    }
}