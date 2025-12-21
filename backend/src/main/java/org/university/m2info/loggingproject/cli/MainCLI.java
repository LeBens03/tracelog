package org.university.m2info.loggingproject.cli;

import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;

@Component
@Command(
        name = "app",
        mixinStandardHelpOptions = true,
        description = "CLI frontend for product management",
        subcommands = {
                UserCLI.class,
                ProductCLI.class,
                SimulationCLI.class
        }
)
public class MainCLI implements Runnable {

    @Override
    public void run() {
        System.out.println("Welcome to the Product Management CLI");
        System.out.println("Use --help to see available commands.");
    }
}
