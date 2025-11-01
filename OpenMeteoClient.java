package org.sdg2.weather;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.sdg2.weather.model.WeatherRecord;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OpenMeteoClient {
    private final OkHttpClient http = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<WeatherRecord> fetchDaily(double lat, double lon, LocalDate start, LocalDate end) throws IOException {
        String url = String.format(
                "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&start_date=%s&end_date=%s&daily=precipitation_sum,temperature_2m_max,temperature_2m_min&timezone=UTC",
                lat, lon, start, end);
        Request req = new Request.Builder().url(url).build();
        try (Response res = http.newCall(req).execute()) {
            if (!res.isSuccessful()) throw new IOException("HTTP " + res.code());
            JsonNode root = mapper.readTree(res.body().byteStream());
            JsonNode daily = root.get("daily");
            List<WeatherRecord> out = new ArrayList<>();
            if (daily == null) return out;
            JsonNode dates = daily.get("time");
            JsonNode rain = daily.get("precipitation_sum");
            JsonNode tmax = daily.get("temperature_2m_max");
            JsonNode tmin = daily.get("temperature_2m_min");
            for (int i = 0; i < dates.size(); i++) {
                LocalDate d = LocalDate.parse(dates.get(i).asText());
                double r = rain.get(i).isNull() ? 0.0 : rain.get(i).asDouble();
                double x = tmax.get(i).isNull() ? Double.NaN : tmax.get(i).asDouble();
                double n = tmin.get(i).isNull() ? Double.NaN : tmin.get(i).asDouble();
                out.add(new WeatherRecord(d, r, x, n));
            }
            return out;
        }
    }
}
