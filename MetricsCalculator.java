package org.sdg2.weather;

import org.sdg2.weather.model.MetricsResult;
import org.sdg2.weather.model.WeatherRecord;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;

public class MetricsCalculator {
    public static List<MetricsResult> computeAll(List<WeatherRecord> recs, double lat, double baseTemp) {
        List<MetricsResult> out = new ArrayList<>();
        int dryRun = 0;
        double rollingRain5 = 0.0;
        for (int i = 0; i < recs.size(); i++) {
            WeatherRecord r = recs.get(i);
            double tmean = (r.tmax() + r.tmin()) / 2.0;
            double gdd = Math.max(0.0, tmean - baseTemp);
            double et0 = Double.isNaN(r.tmax()) || Double.isNaN(r.tmin()) ? 0.0 : hargreaves(lat, r.date().get(ChronoField.DAY_OF_YEAR), r.tmin(), r.tmax());
            dryRun = r.rain() < 1.0 ? dryRun + 1 : 0;
            rollingRain5 += r.rain();
            if (i >= 5) rollingRain5 -= recs.get(i - 5).rain();
            boolean plantingWindow = rollingRain5 >= 25.0 && dryRun == 0;
            MetricsResult m = new MetricsResult();
            m.setDate(r.date());
            m.setRain(r.rain());
            m.setGdd(gdd);
            m.setEt0(et0);
            m.setDrySpellLength(dryRun);
            m.setPlantingWindow(plantingWindow);
            out.add(m);
        }
        return out;
    }

    static double hargreaves(double latDeg, int dayOfYear, double tmin, double tmax) {
        double tmean = (tmax + tmin) / 2.0;
        double ra = extraterrestrialRadiation(latDeg, dayOfYear);
        return 0.0023 * ra * Math.sqrt(Math.max(0.0, tmax - tmin)) * (tmean + 17.8);
    }

    static double extraterrestrialRadiation(double latDeg, int dayOfYear) {
        double lat = Math.toRadians(latDeg);
        double dr = 1 + 0.033 * Math.cos(2 * Math.PI / 365 * dayOfYear);
        double delta = 0.409 * Math.sin(2 * Math.PI / 365 * dayOfYear - 1.39);
        double ws = Math.acos(-Math.tan(lat) * Math.tan(delta));
        double ra = 24 * 60 / Math.PI * 0.0820 * dr * (ws * Math.sin(lat) * Math.sin(delta) + Math.cos(lat) * Math.cos(delta) * Math.sin(ws));
        return ra;
    }
}
