import java.util.Comparator;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * 외부 테스트 라이브러리 없이 실행할 수 있는 프로젝트 자체 점검 도구다.
 *
 * 실행 방법:
 *   javac -encoding UTF-8 -d build src/*.java
 *   java -cp build ProjectSelfTest
 */
public final class ProjectSelfTest {
    private static int passed;
    private static int failed;

    private ProjectSelfTest() {
    }

    public static void main(String[] args) {
        AppLogger.info("프로젝트 자체 점검 시작");

        run("기본 카탈로그 개수", ProjectSelfTest::testCatalogCount);
        run("카탈로그 메타데이터 완전성", ProjectSelfTest::testCatalogMetadata);
        run("카테고리별 최소 의류 존재", ProjectSelfTest::testCategoryCoverage);
        run("이미지 경로 중복 없음", ProjectSelfTest::testUniqueImagePaths);
        run("기본 의류 삭제 방지", ProjectSelfTest::testDefaultItemDeletionProtection);
        run("사용자 의류 추가·중복 방지·삭제", ProjectSelfTest::testCustomItemLifecycle);
        run("추천 적합도 범위와 단조성", ProjectSelfTest::testScoreNormalizer);
        run("TOP 3 적합도 순위 차등", ProjectSelfTest::testRankedSuitabilities);
        run("BMI 계산과 체형 분류", ProjectSelfTest::testUserProfile);
        run("개별 의류·조합 피드백 학습", ProjectSelfTest::testDetailedPreferenceLearning);
        run("사용자 프로필 저장·복원", ProjectSelfTest::testUserProfilePersistence);
        run("사용자 의류 저장·복원·삭제", ProjectSelfTest::testCustomClothingPersistence);
        run("옷장 중복 방지·재실행 복원", ProjectSelfTest::testClosetPersistenceAndDuplicatePrevention);
        run("TOP 3 완전 중복 방지", ProjectSelfTest::testTop3Uniqueness);
        run("저장 파일 백업 복구", ProjectSelfTest::testBackupRecovery);
        run("손상된 프로필 파일 오류 처리", ProjectSelfTest::testCorruptedProfileHandling);

        System.out.println();
        System.out.println("========================================");
        System.out.println("자체 점검 결과: 성공 " + passed + "개 / 실패 " + failed + "개");
        System.out.println("========================================");

        if (failed > 0) {
            throw new IllegalStateException("일부 자체 점검이 실패했습니다.");
        }
    }

    private static void testCatalogCount() {
        Catalog catalog = new Catalog();
        assertEquals(91, catalog.getItems().size(), "기본 카탈로그는 91개여야 합니다.");
    }

    private static void testCatalogMetadata() {
        Catalog catalog = new Catalog();

        for (ClothingItem item : catalog.getItems()) {
            assertNotBlank(item.getName(), "이름 누락");
            assertNotBlank(item.getCategory(), item.getName() + " 카테고리 누락");
            assertNotBlank(item.getColor(), item.getName() + " 색상 누락");
            assertNotBlank(item.getThickness(), item.getName() + " 두께 누락");
            assertNotBlank(item.getStyle(), item.getName() + " 스타일 누락");
            assertNotBlank(item.getImagePath(), item.getName() + " 이미지 경로 누락");
            assertNotBlank(item.getSeasons(), item.getName() + " 계절 누락");
            assertNotBlank(item.getMaterial(), item.getName() + " 소재 누락");
            assertNotBlank(item.getFit(), item.getName() + " 핏 누락");
            assertFalse(item.isCustomItem(), item.getName() + " 기본 의류가 사용자 의류로 표시됨");

            assertTrue(isValidThickness(item.getThickness()),
                    item.getName() + "의 두께 값이 잘못되었습니다: " + item.getThickness());
        }
    }

    private static void testCategoryCoverage() {
        Catalog catalog = new Catalog();
        Set<String> categories = new HashSet<>();

        for (ClothingItem item : catalog.getItems()) {
            categories.add(item.getCategory());
        }

        assertTrue(categories.contains(ClothingConstants.CATEGORY_TOP), "상의가 없습니다.");
        assertTrue(categories.contains(ClothingConstants.CATEGORY_BOTTOM), "하의가 없습니다.");
        assertTrue(categories.contains(ClothingConstants.CATEGORY_SHOES), "신발이 없습니다.");
        assertTrue(categories.contains(ClothingConstants.CATEGORY_HAT), "모자가 없습니다.");
    }

    private static void testUniqueImagePaths() {
        Catalog catalog = new Catalog();
        Set<String> paths = new HashSet<>();

        for (ClothingItem item : catalog.getItems()) {
            assertTrue(paths.add(item.getImagePath()),
                    "중복 이미지 경로가 있습니다: " + item.getImagePath());
        }
    }

    private static void testDefaultItemDeletionProtection() {
        Catalog catalog = new Catalog();
        ClothingItem defaultItem = catalog.getItems().get(0);
        int before = catalog.getItems().size();

        assertFalse(catalog.removeClothingItem(defaultItem),
                "기본 샘플 의류는 삭제되면 안 됩니다.");
        assertEquals(before, catalog.getItems().size(),
                "기본 의류 삭제 시도 후 개수가 바뀌었습니다.");
    }

    private static void testCustomItemLifecycle() {
        Catalog catalog = new Catalog();
        ClothingItem custom = new ClothingItem(
                "자체 점검용 셔츠",
                ClothingConstants.CATEGORY_TOP,
                "테스트 색상",
                ClothingConstants.THICKNESS_THIN,
                ClothingConstants.STYLE_CASUAL,
                "catalog_images/user_added/self_test.png",
                ClothingConstants.SEASON_SUMMER,
                ClothingConstants.MATERIAL_COTTON,
                ClothingConstants.FIT_REGULAR,
                false,
                true);

        int before = catalog.getItems().size();
        catalog.addClothingItem(custom);
        assertEquals(before + 1, catalog.getItems().size(), "사용자 의류 추가 실패");

        catalog.addClothingItem(custom);
        assertEquals(before + 1, catalog.getItems().size(), "중복 사용자 의류가 추가됨");

        assertTrue(catalog.removeClothingItem(custom), "사용자 의류 삭제 실패");
        assertEquals(before, catalog.getItems().size(), "사용자 의류 삭제 후 개수 불일치");
    }

    private static void testScoreNormalizer() {
        int previous = Integer.MIN_VALUE;

        for (int raw = -100; raw <= 200; raw++) {
            int normalized = RecommendationScoreNormalizer.toSuitability(raw);
            assertTrue(normalized >= RecommendationPolicy.SCORE_DISPLAY_MIN,
                    "정규화 점수가 최소값보다 작습니다.");
            assertTrue(normalized <= RecommendationPolicy.SCORE_DISPLAY_MAX,
                    "정규화 점수가 최대값보다 큽니다.");
            assertTrue(normalized >= previous,
                    "원점수가 증가했는데 적합도가 감소했습니다: " + raw);
            previous = normalized;
        }
    }

    private static void testRankedSuitabilities() {
        ClothingItem top = simpleItem("상의", ClothingConstants.CATEGORY_TOP);
        ClothingItem bottom = simpleItem("하의", ClothingConstants.CATEGORY_BOTTOM);
        ClothingItem shoes = simpleItem("신발", ClothingConstants.CATEGORY_SHOES);

        List<OutfitRecommendation> outfits = Arrays.asList(
                new OutfitRecommendation(top, bottom, shoes, null, "", 200),
                new OutfitRecommendation(top, bottom, shoes, null, "", 199),
                new OutfitRecommendation(top, bottom, shoes, null, "", 198));

        List<Integer> scores = RecommendationScoreNormalizer.toRankedSuitabilities(outfits);
        assertEquals(3, scores.size(), "TOP 3 적합도 개수 불일치");
        assertTrue(scores.get(0) > scores.get(1), "1위와 2위 적합도 차등 실패");
        assertTrue(scores.get(1) > scores.get(2), "2위와 3위 적합도 차등 실패");
    }

    private static void testUserProfile() {
        UserProfile slim = new UserProfile(170, 50, "봄 웜", ClothingConstants.STYLE_CASUAL);
        UserProfile normal = new UserProfile(170, 65, "여름 쿨", ClothingConstants.STYLE_MINIMAL);
        UserProfile chubby = new UserProfile(170, 80, "가을 웜", ClothingConstants.STYLE_DANDY);

        assertEquals("Slim", slim.getBodyType(), "마른 체형 분류 오류");
        assertEquals("Normal", normal.getBodyType(), "보통 체형 분류 오류");
        assertEquals("Chubby", chubby.getBodyType(), "체형 분류 오류");
        assertNear(22.49, normal.calculateBMI(), 0.05, "BMI 계산 오류");
    }


    private static void testDetailedPreferenceLearning() {
        Path tempDir;
        try {
            tempDir = Files.createTempDirectory("myfitstyle-pref-test");
        } catch (Exception e) {
            throw new AssertionError("테스트 임시 폴더 생성 실패: " + e.getMessage());
        }
        String preferenceFile = tempDir.resolve("preferences.properties").toString();

        try {
            UserPreferenceManager manager = new UserPreferenceManager(preferenceFile);
            ClothingItem top = simpleItem("테스트 상의", ClothingConstants.CATEGORY_TOP);
            ClothingItem bottom = simpleItem("테스트 하의", ClothingConstants.CATEGORY_BOTTOM);
            ClothingItem shoes = simpleItem("테스트 신발", ClothingConstants.CATEGORY_SHOES);
            OutfitRecommendation outfit = new OutfitRecommendation(
                    top, bottom, shoes, null, "", 100);

            assertEquals(0, manager.getItemPreferenceScore(top),
                    "초기 개별 의류 선호도는 0이어야 합니다.");
            assertEquals(0, manager.getCombinationPreferenceScore(top, bottom, shoes),
                    "초기 조합 선호도는 0이어야 합니다.");

            assertTrue(manager.recordFeedback(outfit, true), "첫 좋아요가 반영되지 않았습니다.");
            assertTrue(manager.getItemPreferenceScore(top) > 0,
                    "좋아요 후 개별 의류 점수가 증가하지 않았습니다.");
            assertTrue(manager.getCombinationPreferenceScore(top, bottom, shoes) > 0,
                    "좋아요 후 조합 점수가 증가하지 않았습니다.");

            assertTrue(manager.recordFeedback(outfit, true), "두 번째 좋아요가 반영되지 않았습니다.");
            assertTrue(manager.recordFeedback(outfit, true), "세 번째 좋아요가 반영되지 않았습니다.");
            assertFalse(manager.recordFeedback(outfit, true),
                    "동일 코디 피드백 상한이 적용되지 않았습니다.");

            assertTrue(manager.recordFeedback(outfit, false),
                    "반대 피드백으로 점수가 조정되지 않았습니다.");
        } finally {
            try {
                Files.deleteIfExists(Path.of(preferenceFile));
                Files.deleteIfExists(Path.of(preferenceFile + ".bak"));
                Files.deleteIfExists(Path.of(preferenceFile + ".tmp"));
                Files.deleteIfExists(tempDir);
            } catch (Exception e) {
                AppLogger.error("피드백 자체 점검 임시 파일 정리 실패: " + e.getMessage());
            }
        }
    }


    private static void testUserProfilePersistence() {
        Path tempDir = createTempDir("myfitstyle-profile-test");
        String profileFile = tempDir.resolve("profile.properties").toString();

        try {
            UserProfileManager manager = new UserProfileManager(profileFile);
            UserProfile original = new UserProfile(
                    171.5,
                    62.3,
                    "여름 쿨톤",
                    ClothingConstants.STYLE_MINIMAL);
            RegionInfo originalRegion = new RegionInfo("서울특별시", 60, 127);

            manager.save(original, originalRegion);
            UserProfileManager.LoadedUserProfile loaded = manager.load();

            assertTrue(loaded != null, "저장한 사용자 프로필을 불러오지 못했습니다.");
            assertNear(original.getHeight(), loaded.getProfile().getHeight(), 0.001,
                    "프로필 키 복원 오류");
            assertNear(original.getWeight(), loaded.getProfile().getWeight(), 0.001,
                    "프로필 몸무게 복원 오류");
            assertEquals(original.getPersonalColor(), loaded.getProfile().getPersonalColor(),
                    "퍼스널 컬러 복원 오류");
            assertEquals(original.getPreferredStyle(), loaded.getProfile().getPreferredStyle(),
                    "선호 스타일 복원 오류");
            assertEquals(originalRegion.getRegionName(), loaded.getRegionName(),
                    "지역명 복원 오류");
        } catch (IOException e) {
            throw new AssertionError("사용자 프로필 저장·복원 실패: " + e.getMessage());
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static void testCustomClothingPersistence() {
        Path tempDir = createTempDir("myfitstyle-custom-test");
        String customFile = tempDir.resolve("custom_clothes.txt").toString();
        CustomClothingManager manager = new CustomClothingManager(customFile);
        ClothingItem custom = new ClothingItem(
                "테스트 민트 셔츠",
                ClothingConstants.CATEGORY_TOP,
                "민트",
                ClothingConstants.THICKNESS_THIN,
                ClothingConstants.STYLE_MINIMAL,
                "catalog_images/user_added/test_mint.png",
                ClothingConstants.SEASON_SUMMER,
                ClothingConstants.MATERIAL_LINEN,
                ClothingConstants.FIT_REGULAR,
                false,
                true);

        try {
            manager.addCustomClothing(custom);
            manager.addCustomClothing(custom);

            List<ClothingItem> loaded = manager.loadCustomClothes();
            assertEquals(1, loaded.size(), "사용자 의류 중복 저장 방지 실패");
            ClothingItem restored = loaded.get(0);
            assertEquals(custom.getName(), restored.getName(), "사용자 의류 이름 복원 오류");
            assertEquals(custom.getColor(), restored.getColor(), "사용자 의류 색상 복원 오류");
            assertEquals(custom.getSeasons(), restored.getSeasons(), "사용자 의류 계절 복원 오류");
            assertEquals(custom.getMaterial(), restored.getMaterial(), "사용자 의류 소재 복원 오류");
            assertEquals(custom.getFit(), restored.getFit(), "사용자 의류 핏 복원 오류");
            assertTrue(restored.isCustomItem(), "복원된 사용자 의류의 customItem 값 오류");

            manager.removeCustomClothing(custom);
            assertEquals(0, manager.loadCustomClothes().size(), "사용자 의류 영구 삭제 실패");
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static void testClosetPersistenceAndDuplicatePrevention() {
        Path tempDir = createTempDir("myfitstyle-closet-test");
        String closetFile = tempDir.resolve("closet.txt").toString();
        Catalog catalog = new Catalog();
        ClothingItem first = catalog.getItems().get(0);

        try {
            Closet closet = new Closet(catalog, closetFile);
            closet.addItem(first);
            closet.addItem(first);
            assertEquals(1, closet.getSize(), "옷장 중복 추가 방지 실패");

            Closet restored = new Closet(catalog, closetFile);
            assertEquals(1, restored.getSize(), "옷장 재실행 복원 실패");
            assertTrue(restored.getAllItems().get(0) == first,
                    "옷장 복원 시 Catalog의 동일 객체를 재사용하지 못했습니다.");

            restored.removeItem(first);
            Closet emptyAfterDelete = new Closet(catalog, closetFile);
            assertEquals(0, emptyAfterDelete.getSize(), "옷장 삭제 결과가 파일에 반영되지 않았습니다.");
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static void testTop3Uniqueness() {
        Path tempDir = createTempDir("myfitstyle-top3-test");
        String closetFile = tempDir.resolve("closet.txt").toString();
        String preferenceFile = tempDir.resolve("preferences.properties").toString();

        try {
            Closet closet = new Closet(null, closetFile);
            closet.addItem(simpleItem("상의 A", ClothingConstants.CATEGORY_TOP));
            closet.addItem(simpleItem("상의 B", ClothingConstants.CATEGORY_TOP));
            closet.addItem(simpleItem("상의 C", ClothingConstants.CATEGORY_TOP));
            closet.addItem(simpleItem("하의 A", ClothingConstants.CATEGORY_BOTTOM));
            closet.addItem(simpleItem("하의 B", ClothingConstants.CATEGORY_BOTTOM));
            closet.addItem(simpleItem("하의 C", ClothingConstants.CATEGORY_BOTTOM));
            closet.addItem(simpleItem("신발 A", ClothingConstants.CATEGORY_SHOES));
            closet.addItem(simpleItem("신발 B", ClothingConstants.CATEGORY_SHOES));
            closet.addItem(simpleItem("신발 C", ClothingConstants.CATEGORY_SHOES));

            RecommendationEngine engine = new RecommendationEngine(
                    new UserPreferenceManager(preferenceFile));
            UserProfile profile = new UserProfile(
                    170,
                    65,
                    "여름 쿨톤",
                    ClothingConstants.STYLE_CASUAL);

            List<OutfitRecommendation> top3 = engine.recommendTop3(closet, profile, 24.0);
            assertEquals(3, top3.size(), "TOP 3 추천 개수 오류");

            Set<String> combinations = new HashSet<>();
            for (OutfitRecommendation outfit : top3) {
                String key = outfit.getTop().getImagePath()
                        + "|" + outfit.getBottom().getImagePath()
                        + "|" + outfit.getShoes().getImagePath();
                assertTrue(combinations.add(key), "TOP 3에 완전히 같은 코디가 중복되었습니다.");
            }

            assertTrue(top3.get(0).getScore() >= top3.get(1).getScore(),
                    "1위 추천 점수가 2위보다 낮습니다.");
            assertTrue(top3.get(1).getScore() >= top3.get(2).getScore(),
                    "2위 추천 점수가 3위보다 낮습니다.");
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static void testBackupRecovery() {
        Path tempDir = createTempDir("myfitstyle-backup-test");
        String fileName = tempDir.resolve("data.txt").toString();

        try {
            SafeFileStorage.writeTextAtomically(fileName, writer -> writer.write("first"));
            SafeFileStorage.writeTextAtomically(fileName, writer -> writer.write("second"));

            Path primary = Path.of(fileName);
            Path backup = Path.of(fileName + ".bak");
            assertTrue(Files.exists(backup), "두 번째 저장 후 백업 파일이 생성되지 않았습니다.");
            assertEquals("first", Files.readString(backup, StandardCharsets.UTF_8),
                    "백업 파일 내용이 이전 버전과 다릅니다.");

            Files.delete(primary);
            Path readable = SafeFileStorage.findReadableFile(fileName).toPath();
            assertEquals(backup.toAbsolutePath().toString(), readable.toAbsolutePath().toString(),
                    "원본이 없을 때 백업 파일을 선택하지 못했습니다.");
        } catch (IOException e) {
            throw new AssertionError("백업 복구 테스트 실패: " + e.getMessage());
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static void testCorruptedProfileHandling() {
        Path tempDir = createTempDir("myfitstyle-corrupt-profile-test");
        String profileFile = tempDir.resolve("profile.properties").toString();

        try {
            Files.writeString(
                    Path.of(profileFile),
                    "height=not-a-number\nweight=60\npersonalColor=봄 웜톤\npreferredStyle=캐주얼\nregionName=용인시\n",
                    StandardCharsets.UTF_8);

            UserProfileManager manager = new UserProfileManager(profileFile);
            boolean failedAsExpected = false;
            try {
                manager.load();
            } catch (IOException expected) {
                failedAsExpected = true;
            }
            assertTrue(failedAsExpected,
                    "손상된 프로필 숫자 형식이 오류 없이 통과했습니다.");
        } catch (IOException e) {
            throw new AssertionError("손상 프로필 테스트 파일 생성 실패: " + e.getMessage());
        } finally {
            deleteTestFiles(tempDir);
        }
    }

    private static Path createTempDir(String prefix) {
        try {
            return Files.createTempDirectory(prefix);
        } catch (IOException e) {
            throw new AssertionError("테스트 임시 폴더 생성 실패: " + e.getMessage());
        }
    }

    private static void deleteTestFiles(Path tempDir) {
        if (tempDir == null) return;
        try {
            if (Files.exists(tempDir)) {
                try (java.util.stream.Stream<Path> paths = Files.walk(tempDir)) {
                    paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            AppLogger.error("테스트 임시 파일 정리 실패: " + path);
                        }
                    });
                }
            }
        } catch (IOException e) {
            AppLogger.error("테스트 임시 폴더 정리 실패: " + e.getMessage());
        }
    }

    private static ClothingItem simpleItem(String name, String category) {
        return new ClothingItem(
                name,
                category,
                "검정",
                ClothingConstants.THICKNESS_MEDIUM,
                ClothingConstants.STYLE_CASUAL,
                "test/" + name + ".png",
                ClothingConstants.SEASON_ALL,
                ClothingConstants.MATERIAL_COTTON,
                ClothingConstants.FIT_REGULAR,
                false,
                false);
    }

    private static boolean isValidThickness(String value) {
        return ClothingConstants.THICKNESS_THIN.equals(value)
                || ClothingConstants.THICKNESS_MEDIUM.equals(value)
                || ClothingConstants.THICKNESS_THICK.equals(value)
                || ClothingConstants.THICKNESS_VERY_THICK.equals(value);
    }

    private static void run(String name, TestCase testCase) {
        try {
            testCase.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable error) {
            failed++;
            System.err.println("[FAIL] " + name + " - " + error.getMessage());
        }
    }

    private static void assertNotBlank(String value, String message) {
        assertTrue(value != null && !value.trim().isEmpty(), message);
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertEquals(String expected, String actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void assertNear(double expected, double actual, double tolerance, String message) {
        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void run();
    }
}
