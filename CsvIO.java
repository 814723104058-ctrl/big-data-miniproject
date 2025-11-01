package org.sdg2.weather;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.sdg2.weather.model.MetricsResult;
import org.sdg2.weather.model.WeatherRecord;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CsvIO {
    public static void writeWeather(Path path, List<WeatherRecord> recs) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path);
             CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.withHeader("date","rain_mm","tmax_c","tmin_c"))) {
            for (WeatherRecord r : recs) {
                p.printRecord(r.date().toString(), r.rain(), r.tmax(), r.tmin());
            }
        }
    }

    public static List<WeatherRecord> readWeather(Path path) throws IOException {
        try (Reader r = Files.newBufferedReader(path)) {
            Iterable<CSVRecord> it = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(r);
            List<WeatherRecord> out = new ArrayList<>();
            for (CSVRecord rec : it) {
                LocalDate d = LocalDate.parse(rec.get("date"));
                double rain = Double.parseDouble(rec.get("rain_mm"));
                double tmax = Double.parseDouble(rec.get("tmax_c"));
                double tmin = Double.parseDouble(rec.get("tmin_c"));
                out.add(new WeatherRecord(d, rain, tmax, tmin));
            }
            return out;
        }
    }

    public static void writeMetrics(Path path, List<MetricsResult> metrics) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path);
             CSVPrinter p = new CSVPrinter(w, CSVFormat.DEFAULT.withHeader("date","rain_mm","gdd","et0","dry_spell_length","planting_window"))) {
            for (MetricsResult m : metrics) {
                p.printRecord(m.getDate().toString(), m.getRain(), m.getGdd(), m.getEt0(), m.getDrySpellLength(), m.isPlantingWindow());
            }
        }
    }

    public static List<MetricsResult> readMetrics(Path path) throws IOException {
        try (Reader r = Files.newBufferedReader(path)) {
            Iterable<CSVRecord> it = CSVFormat.DEFAULT.withFirstRecordAsHeader().parse(r);
            List<MetricsResult> out = new ArrayList<>();
            for (CSVRecord rec : it) {
                MetricsResult m = new MetricsResult();
                m.setDate(LocalDate.parse(rec.get("date")));
                m.setRain(Double.parseDouble(rec.get("rain_mm")));
                m.setGdd(Double.parseDouble(rec.get("gdd")));
                m.setEt0(Double.parseDouble(rec.get("et0")));
                m.setDrySpellLength(Integer.parseInt(rec.get("dry_spell_length")));
                m.setPlantingWindow(Boolean.parseBoolean(rec.get("planting_window")));
                out.add(m);
            }
            return out;
        }
    }
}
