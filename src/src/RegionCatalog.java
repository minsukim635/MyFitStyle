import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

public class RegionCatalog {

    private final ArrayList<RegionInfo> regions;

    public RegionCatalog() {
        regions = new ArrayList<>();

        try {
            loadRegionsFromCsv();
        } catch (IOException e) {
            AppLogger.info(
                    "regions.csv 파일을 읽지 못했습니다.");

            AppLogger.info(
                    "오류 내용: " + e.getMessage());

            loadDefaultRegions();
        }
    }

    private void loadRegionsFromCsv()
            throws IOException {

        Path csvPath = Path.of(AppFiles.REGIONS_FILE);

        if (!Files.exists(csvPath)) {
            throw new IOException(
                    "프로젝트 폴더에서 regions.csv를 찾을 수 없습니다.");
        }

        try (
                BufferedReader reader = Files.newBufferedReader(
                        csvPath,
                        StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (firstLine) {
                    firstLine = false;

                    if (line.startsWith("지역명")) {
                        continue;
                    }
                }

                String[] values = line.split(",");

                if (values.length != 3) {
                    AppLogger.info(
                            "잘못된 지역 데이터 건너뜀: "
                                    + line);

                    continue;
                }

                String regionName = values[0].trim();

                try {
                    int nx = Integer.parseInt(
                            values[1].trim());

                    int ny = Integer.parseInt(
                            values[2].trim());

                    regions.add(
                            new RegionInfo(
                                    regionName,
                                    nx,
                                    ny));

                } catch (NumberFormatException e) {
                    AppLogger.info(
                            "좌표가 숫자가 아닌 지역 건너뜀: "
                                    + line);
                }
            }
        }

        if (regions.isEmpty()) {
            throw new IOException(
                    "regions.csv에 정상적인 지역 데이터가 없습니다.");
        }

        AppLogger.info(
                "regions.csv에서 지역 "
                        + regions.size()
                        + "개를 불러왔습니다.");
    }

    private void loadDefaultRegions() {
        regions.clear();

        regions.add(
                new RegionInfo(
                        "서울특별시",
                        60,
                        127));

        regions.add(
                new RegionInfo(
                        "경기도 용인시",
                        62,
                        120));

        regions.add(
                new RegionInfo(
                        "부산광역시",
                        98,
                        76));

        AppLogger.info(
                "기본 지역 목록을 사용합니다.");
    }

    public ArrayList<RegionInfo> getRegions() {
        return regions;
    }

    public RegionInfo findRegionByName(
            String regionName) {
        for (RegionInfo region : regions) {
            if (region.getRegionName()
                    .equals(regionName)) {
                return region;
            }
        }

        return null;
    }

    public int getSize() {
        return regions.size();
    }
}