import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class WeatherApp {

    private static final String API_KEY = "72ca0c9c-1a58-41a6-a2b6-a3ca9df18d07";

    public static void main(String[] args) throws Exception {
        // Координаты Петропавловска-Камчатского
        double lat = 53.05;
        double lon = 158.65;
        int limit = 3; // Количество дней прогноза

        // Формируем URL запроса
        String url = String.format(Locale.US,
                "https://api.weather.yandex.ru/v2/forecast?lat=%f&lon=%f&limit=%d",
                lat, lon, limit);

        System.out.println("URL запроса: " + url);

        // Создаём и отправляем GET-запрос
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Yandex-Weather-Key", API_KEY)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Полный JSON ответ:");
        System.out.println(response.body());

        // Разбор JSON-ответа
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        // Текущая температура
        int currentTemp = root.path("fact").path("temp").asInt();
        System.out.println("Текущая температура: " + currentTemp + "°C");

        // Средняя температура за limit дней из forecasts[*].parts.day.temp_avg
        JsonNode forecasts = root.path("forecasts");
        double sumTempAvg = 0;
        int count = 0;

        for (JsonNode day : forecasts) {
            JsonNode dayPart = day.path("parts").path("day");

            if (dayPart.has("temp_avg")) {
                double tempAvg = dayPart.path("temp_avg").asDouble();
                sumTempAvg += tempAvg;
                count++;
            }
        }

        if (count > 0) {
            double averageTemp = sumTempAvg / count;
            System.out.printf("Средняя температура за %d дней: %.2f°C%n", count, averageTemp);
        } else {
            System.out.println(" Не удалось найти temp_avg в данных прогноза.");
        }
    }
}