public class KmaWeatherInfo {

    private double temperature;
    private int humidity;
    private double rainfall;
    private int precipitationType;
    private double windSpeed;

    public KmaWeatherInfo(
            double temperature,
            int humidity,
            double rainfall,
            int precipitationType,
            double windSpeed) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.rainfall = rainfall;
        this.precipitationType = precipitationType;
        this.windSpeed = windSpeed;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getHumidity() {
        return humidity;
    }

    public double getRainfall() {
        return rainfall;
    }

    public int getPrecipitationType() {
        return precipitationType;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public String getWeatherDescription() {
        switch (precipitationType) {
            case 0:
                return "강수 없음";
            case 1:
                return "비";
            case 2:
                return "비 또는 눈";
            case 3:
                return "눈";
            case 5:
                return "빗방울";
            case 6:
                return "빗방울 또는 눈날림";
            case 7:
                return "눈날림";
            default:
                return "알 수 없음";
        }
    }

    @Override
    public String toString() {
        return "현재 기온: " + temperature + "°C"
                + "\n습도: " + humidity + "%"
                + "\n1시간 강수량: " + rainfall + "mm"
                + "\n강수 상태: " + getWeatherDescription()
                + "\n풍속: " + windSpeed + "m/s";
    }
}