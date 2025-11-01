package org.sdg2.weather;

import org.sdg2.weather.model.MetricsResult;
import org.sdg2.weather.model.WeatherRecord;
import picocli.CommandLine;

import java.nio.file.Path;
import java.util.List;

@CommandLine.Command(name = "compute", description = "Compute agronomic metrics from weather CSV")
public class ComputeCommand implements Runnable {
    @CommandLine.Option(names = "--input", required = true)
    Path input;
    @CommandLine.Option(names = "--lat", required = true)
    double lat;
    @CommandLine.Option(names = "--baseTemp", required = true, description = "GDD base temperature (C)")
    double baseTemp;
    @CommandLine.Option(names = "--out", required = true)
    Path out;

    public void run() {
        try {
            List<WeatherRecord> recs = CsvIO.readWeather(input);
            List<MetricsResult> metrics = MetricsCalculator.computeAll(recs, lat, baseTemp);
            CsvIO.writeMetrics(out, metrics);
            System.out.println("Saved: " + out.toAbsolutePath());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
