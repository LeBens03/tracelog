package org.university.m2info.loggingproject.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import picocli.CommandLine;

@Component
public class CLIRunner implements CommandLineRunner {

    private final CommandLine.IFactory factory;
    private final MainCLI mainCLI;

    public CLIRunner(CommandLine.IFactory factory, MainCLI mainCLI) {
        this.factory = factory;
        this.mainCLI = mainCLI;
    }

    @Override
    public void run(String... args) {
        new CommandLine(mainCLI, factory).execute(args);
    }
}
