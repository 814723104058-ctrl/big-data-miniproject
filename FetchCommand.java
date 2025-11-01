package org.sdg2.weather;

import org.sdg2.weather.model.WeatherRecord;
import picocli.CommandLine;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

@CommandLine.Command(name = "fetch", description = "Fetch daily weather from Open-Meteo and save to CSV")
public class FetchCommand implements Runnable {
    @CommandLine.Option(names = "--lat", required = true)
    double lat;
    @CommandLine.Option(names = "--lon", required = true)
    double lon;
    @CommandLine.Option(names = "--start", required = true, description = "YYYY-MM-DD")
    String start;
    @CommandLine.Option(names = "--end", required = true, description = "YYYY-MM-DD")
    String end;
    @CommandLine.Option(names = "--out", required = true)
    Path out;

    public void run() {
        try {
            OpenMeteoClient client = new OpenMeteoClient();
            LocalDate s = LocalDate.parse(start);
            LocalDate e = LocalDate.parse(end);
            List<WeatherRecord> recs = client.fetchDaily(lat, lon, s, e);
            CsvIO.writeWeather(out, recs);
            System.out.println("Saved: " + out.toAbsolutePath());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
