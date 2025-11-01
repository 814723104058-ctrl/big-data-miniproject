package org.sdg2.weather;

import picocli.CommandLine;

@CommandLine.Command(
        name = "sdg2-weather",
        mixinStandardHelpOptions = true,
        version = "0.1.0",
        subcommands = {
                FetchCommand.class,
                ComputeCommand.class,
                SummaryCommand.class
        }
)
public class WeatherCli implements Runnable {
    public void run() {}

    public static void main(String[] args) {
        int exitCode = new CommandLine(new WeatherCli()).execute(args);
        System.exit(exitCode);
    }
}
