# SDG2 Weather Miner (Java)

Java 17 + Maven CLI tool to fetch weather (Open-Meteo) and compute agronomic metrics for SDG2 planning.

## Build

- Requires Java 17 and Maven.
- In project root:

```
mvn -q -DskipTests package
```

Produces `target/sdg2-weather-miner-0.1.0-jar-with-dependencies.jar`.

## Usage

- Fetch daily weather to CSV:

```
java -jar target/sdg2-weather-miner-0.1.0-jar-with-dependencies.jar fetch --lat 17.385 --lon 78.4867 --start 2024-06-01 --end 2024-09-30 --out data.csv
```

- Compute metrics (GDD base 10°C, include ET0 and dry spells):

```
java -jar target/sdg2-weather-miner-0.1.0-jar-with-dependencies.jar compute --input data.csv --lat 17.385 --baseTemp 10 --out metrics.csv
```

- Print a summary from metrics:

```
java -jar target/sdg2-weather-miner-0.1.0-jar-with-dependencies.jar summary --metrics metrics.csv
```

## Metrics

- Rain (mm): daily rainfall.
- GDD: max(0, (Tmax+Tmin)/2 - baseTemp).
- ET0: Hargreaves-Samani using latitude and day-of-year.
- Dry spell length: consecutive days with rain < 1 mm.
- Planting window: rolling 5-day rain ≥ 25 mm with no ongoing dry spell.

## Notes

- Data source: Open-Meteo (no API key).
- Timezone UTC. Adjust thresholds for your crops/region as needed.
