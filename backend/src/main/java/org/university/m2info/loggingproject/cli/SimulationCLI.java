package org.university.m2info.loggingproject.cli;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.university.m2info.loggingproject.logging.LogParser;
import picocli.CommandLine.*;

import java.io.IOException;

@Component
@Command(name = "simulate", description = "Run log simulation")
@RequiredArgsConstructor
public class SimulationCLI implements Runnable {

    private final LogSimulationRunner runner;

    @Option(names = {"-p", "--highPriceThreshold"}, description = "High price threshold for expensive product searches")
    private double highPriceThreshold = 1000.0; // default value

    @Override
    public void run() {
        runner.run(highPriceThreshold);

        LogParser parser = new LogParser();
        parser.setHighPriceThreshold(highPriceThreshold);
        try {
            parser.parseLogFile("logs/user-operations.json");
            parser.finalizeProfiles();
            parser.printStatistics();
            parser.saveProfiles("profiles");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}