import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class KmaWeatherService {

        private static final String API_URL = "https://apis.data.go.kr/1360000/"
                        + "VilageFcstInfoService_2.0/"
                        + "getUltraSrtNcst";

        private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

        private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

        private final HttpClient client;

        public KmaWeatherService() {
                client = HttpClient.newBuilder()
                                .connectTimeout(CONNECT_TIMEOUT)
                                .build();
        }

        public KmaWeatherInfo getCurrentWeather(
                        int nx,
                        int ny) throws IOException, InterruptedException {

                String serviceKey = loadServiceKey();

                LocalDateTime requestTime = LocalDateTime.now(
                                ZoneId.of("Asia/Seoul")).minusHours(1);

                String baseDate = requestTime.format(
                                DateTimeFormatter.ofPattern("yyyyMMdd"));

                String baseTime = requestTime.format(
                                DateTimeFormatter.ofPattern("HH00"));

                String encodedServiceKey = URLEncoder.encode(
                                serviceKey,
                                StandardCharsets.UTF_8);

                String requestUrl = API_URL
                                + "?serviceKey=" + encodedServiceKey
                                + "&pageNo=1"
                                + "&numOfRows=1000"
                                + "&dataType=JSON"
                                + "&base_date=" + baseDate
                                + "&base_time=" + baseTime
                                + "&nx=" + nx
                                + "&ny=" + ny;

                AppLogger.info("기상청 기준 날짜: " + baseDate);
                AppLogger.info("기상청 기준 시간: " + baseTime);
                AppLogger.info("격자좌표: nx=" + nx + ", ny=" + ny);

                String json = sendRequest(requestUrl);

                checkApiResult(json);

                double temperature = extractObservationValue(json, "T1H");

                int humidity = (int) extractObservationValue(json, "REH");

                double rainfall = extractObservationValue(json, "RN1");

                int precipitationType = (int) extractObservationValue(json, "PTY");

                double windSpeed = extractObservationValue(json, "WSD");

                return new KmaWeatherInfo(
                                temperature,
                                humidity,
                                rainfall,
                                precipitationType,
                                windSpeed);
        }

        /**
         * 프로젝트 최상위 폴더의 .env 파일에서
         * KMA_API_KEY 값을 읽는다.
         */
        private String loadServiceKey() throws IOException {
                try {
                        String serviceKey = EnvLoader.get("KMA_API_KEY");

                        if (serviceKey == null || serviceKey.isBlank()) {
                                throw new IOException(
                                                ".env 파일의 KMA_API_KEY 값이 비어 있습니다.");
                        }

                        return serviceKey.trim();

                } catch (IllegalStateException e) {
                        throw new IOException(
                                        "기상청 API 인증키를 불러오지 못했습니다.\n"
                                                        + e.getMessage(),
                                        e);
                }
        }

        private String sendRequest(String url)
                        throws IOException, InterruptedException {

                HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create(url))
                                .timeout(REQUEST_TIMEOUT)
                                .GET()
                                .build();

                try {
                        HttpResponse<String> response = client.send(
                                        request,
                                        HttpResponse.BodyHandlers.ofString(
                                                        StandardCharsets.UTF_8));

                        if (response.statusCode() != 200) {
                                throw new IOException(
                                                "기상청 서버 요청에 실패했습니다.\n"
                                                                + "HTTP 상태 코드: "
                                                                + response.statusCode());
                        }

                        String body = response.body();

                        if (body == null || body.isBlank()) {
                                throw new IOException(
                                                "기상청 서버에서 빈 응답을 받았습니다.\n"
                                                                + "잠시 후 다시 시도해주세요.");
                        }

                        return body;

                } catch (HttpTimeoutException e) {
                        throw new IOException(
                                        "기상청 서버 응답 시간이 초과되었습니다.\n"
                                                        + "인터넷 연결을 확인한 뒤 다시 시도해주세요.",
                                        e);

                } catch (ConnectException e) {
                        throw new IOException(
                                        "기상청 서버에 연결할 수 없습니다.\n"
                                                        + "인터넷 연결 상태를 확인해주세요.",
                                        e);

                } catch (IllegalArgumentException e) {
                        throw new IOException(
                                        "기상청 API 요청 주소를 만드는 중 오류가 발생했습니다.",
                                        e);
                }
        }

        private void checkApiResult(String json)
                        throws IOException {

                if (!json.contains("\"resultCode\"")) {

                        if (json.contains(
                                        "SERVICE_KEY_IS_NOT_REGISTERED_ERROR")
                                        || json.contains(
                                                        "SERVICE_KEY_IS_NOT_REGISTERED")) {

                                throw new IOException(
                                                "기상청 인증키가 등록되지 않았거나 "
                                                                + "사용할 수 없는 상태입니다.");
                        }

                        if (json.trim().startsWith("<")) {
                                throw new IOException(
                                                "기상청 서버가 JSON이 아닌 "
                                                                + "오류 응답을 보냈습니다.\n"
                                                                + "인증키와 API 활용 신청 상태를 "
                                                                + "확인해주세요.");
                        }

                        throw new IOException(
                                        "기상청 응답 형식을 확인할 수 없습니다.");
                }

                String resultCode = extractStringValue(
                                json,
                                "\"resultCode\":\"");

                String resultMessage = extractStringValue(
                                json,
                                "\"resultMsg\":\"");

                if (!resultCode.equals("00")) {
                        throw new IOException(
                                        "기상청 API 오류가 발생했습니다.\n"
                                                        + "오류 코드: " + resultCode + "\n"
                                                        + "오류 내용: " + resultMessage);
                }
        }

        private double extractObservationValue(
                        String json,
                        String category) throws IOException {

                String categoryText = "\"category\":\"" + category + "\"";

                int categoryIndex = json.indexOf(categoryText);

                if (categoryIndex == -1) {
                        throw new IOException(
                                        getCategoryName(category)
                                                        + " 정보를 기상청 응답에서 "
                                                        + "찾지 못했습니다.");
                }

                String observationKey = "\"obsrValue\":\"";

                int valueKeyIndex = json.indexOf(
                                observationKey,
                                categoryIndex);

                if (valueKeyIndex == -1) {
                        throw new IOException(
                                        getCategoryName(category)
                                                        + " 관측값을 찾지 못했습니다.");
                }

                int valueStart = valueKeyIndex + observationKey.length();

                int valueEnd = json.indexOf(
                                "\"",
                                valueStart);

                if (valueEnd == -1) {
                        throw new IOException(
                                        getCategoryName(category)
                                                        + " 관측값의 형식이 올바르지 않습니다.");
                }

                String valueText = json.substring(
                                valueStart,
                                valueEnd).trim();

                try {
                        return Double.parseDouble(valueText);

                } catch (NumberFormatException e) {
                        throw new IOException(
                                        getCategoryName(category)
                                                        + " 값을 숫자로 변환하지 못했습니다: "
                                                        + valueText,
                                        e);
                }
        }

        private String extractStringValue(
                        String json,
                        String key) throws IOException {

                int keyIndex = json.indexOf(key);

                if (keyIndex == -1) {
                        throw new IOException(
                                        "기상청 응답에서 필요한 값을 찾지 못했습니다.");
                }

                int valueStart = keyIndex + key.length();
                int valueEnd = json.indexOf("\"", valueStart);

                if (valueEnd == -1) {
                        throw new IOException(
                                        "기상청 응답의 문자열 형식이 "
                                                        + "올바르지 않습니다.");
                }

                return json.substring(valueStart, valueEnd);
        }

        private String getCategoryName(String category) {
                return switch (category) {
                        case "T1H" -> "기온";
                        case "REH" -> "습도";
                        case "RN1" -> "1시간 강수량";
                        case "PTY" -> "강수 형태";
                        case "WSD" -> "풍속";
                        default -> category;
                };
        }
}