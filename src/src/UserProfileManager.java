import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class UserProfileManager {
    private final String profileFile;

    public UserProfileManager() {
        this(AppFiles.USER_PROFILE_FILE);
    }

    UserProfileManager(String profileFile) {
        this.profileFile = profileFile;
    }

    public void save(UserProfile profile, RegionInfo region) throws IOException {
        if (profile == null) {
            throw new IllegalArgumentException("저장할 사용자 정보가 없습니다.");
        }
        if (region == null) {
            throw new IllegalArgumentException("저장할 지역 정보가 없습니다.");
        }

        Properties properties = new Properties();
        properties.setProperty("height", String.valueOf(profile.getHeight()));
        properties.setProperty("weight", String.valueOf(profile.getWeight()));
        properties.setProperty("personalColor", profile.getPersonalColor());
        properties.setProperty("preferredStyle", profile.getPreferredStyle());
        properties.setProperty("regionName", region.getRegionName());

        SafeFileStorage.writePropertiesAtomically(
                profileFile,
                properties,
                "MyFitStyle user profile");
    }

    public LoadedUserProfile load() throws IOException {
        File readableProfileFile = SafeFileStorage.findReadableFile(profileFile);
        if (!readableProfileFile.exists()) {
            return null;
        }

        Properties properties = new Properties();
        try (FileInputStream inputStream = new FileInputStream(readableProfileFile)) {
            properties.load(inputStream);
        }

        try {
            double height = Double.parseDouble(requireProperty(properties, "height"));
            double weight = Double.parseDouble(requireProperty(properties, "weight"));
            String personalColor = properties.getProperty("personalColor", "봄 웜톤").trim();
            String preferredStyle = properties.getProperty("preferredStyle", ClothingConstants.STYLE_CASUAL).trim();
            String regionName = properties.getProperty("regionName", "").trim();

            if (height <= 0 || weight <= 0) {
                throw new IllegalArgumentException("키와 몸무게는 0보다 커야 합니다.");
            }

            UserProfile profile = new UserProfile(
                    height,
                    weight,
                    personalColor,
                    preferredStyle);

            return new LoadedUserProfile(profile, regionName);
        } catch (NumberFormatException e) {
            throw new IOException("사용자 정보 파일의 숫자 형식이 올바르지 않습니다.", e);
        } catch (IllegalArgumentException e) {
            throw new IOException("사용자 정보 파일의 내용이 올바르지 않습니다: " + e.getMessage(), e);
        }
    }

    private String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " 값이 없습니다.");
        }
        return value.trim();
    }

    public static class LoadedUserProfile {
        private final UserProfile profile;
        private final String regionName;

        public LoadedUserProfile(UserProfile profile, String regionName) {
            this.profile = profile;
            this.regionName = regionName;
        }

        public UserProfile getProfile() {
            return profile;
        }

        public String getRegionName() {
            return regionName;
        }
    }
}
