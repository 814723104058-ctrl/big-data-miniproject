package org.sdg2.weather;

import org.sdg2.weather.model.MetricsResult;
import picocli.CommandLine;

import java.nio.file.Path;
import java.util.List;

@CommandLine.Command(name = "summary", description = "Print summary from metrics CSV")
public class SummaryCommand implements Runnable {
    @CommandLine.Option(names = "--metrics", required = true)
    Path metricsPath;

    public void run() {
        try {
            List<MetricsResult> metrics = CsvIO.readMetrics(metricsPath);
            if (metrics.isEmpty()) {
                System.out.println("No metrics");
                return;
            }
            double totalRain = metrics.stream().mapToDouble(MetricsResult::getRain).sum();
            long drySpells = metrics.stream().filter(m -> m.getDrySpellLength() > 0).count();
            double gddSum = metrics.stream().mapToDouble(MetricsResult::getGdd).sum();
            System.out.println("Total rain (mm): " + String.format("%.1f", totalRain));
            System.out.println("Days with dry-spell continuation: " + drySpells);
            System.out.println("Total GDD: " + String.format("%.1f", gddSum));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
