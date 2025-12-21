package org.umontpellier.m2info.hooks;

import io.cucumber.java.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.umontpellier.m2info.utils.DriverManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Cucumber Hooks - UI-only test lifecycle management
 */
public class Hooks {

    private static final Logger logger = LoggerFactory.getLogger(Hooks.class);
    private WebDriver driver;

    // ========= BEFORE ALL =========

    @BeforeAll
    public static void beforeAll() {
        logger.info("╔════════════════════════════════════════════════════════╗");
        logger.info("║   🚀 STARTING CUCUMBER UI TEST SUITE                  ║");
        logger.info("╚════════════════════════════════════════════════════════╝");

        createReportDirectories();
        DriverManager.loadConfiguration();

        logger.info("UI Base URL: {}", DriverManager.getBaseUrl());
    }

    // ========= BEFORE EACH SCENARIO =========

    @Before
    public void beforeScenario(Scenario scenario) {
        logger.info("\n Executing scenario: {}", scenario.getName());
        logger.info("   Tags: {}", scenario.getSourceTagNames());

        driver = DriverManager.getDriver();
        DriverManager.logScenarioStart(scenario.getName());
    }

    // ========= AFTER EACH STEP (DEBUG) =========

    @AfterStep
    public void afterStep(Scenario scenario) {
        if (DriverManager.isDebugMode()) {
            takeScreenshot(scenario, "step");
        }
    }

    // ========= AFTER EACH SCENARIO =========

    @After
    public void afterScenario(Scenario scenario) {
        if (scenario.isFailed()) {
            logger.error("FAILED: {}", scenario.getName());

            takeScreenshot(scenario, "failure");
            DriverManager.logScenarioFailure(scenario.getName(), "Scenario failed");

            logBrowserConsoleErrors();
        } else {
            logger.info("PASSED: {}", scenario.getName());
            DriverManager.logScenarioSuccess(scenario.getName());
        }

        DriverManager.quitDriver();
    }

    // ========= AFTER ALL =========

    @AfterAll
    public static void afterAll() {
        logger.info("\n╔════════════════════════════════════════════════════════╗");
        logger.info("║   ✅ CUCUMBER UI TEST SUITE COMPLETED                 ║");
        logger.info("╚════════════════════════════════════════════════════════╝");

        generateFinalReport();
        DriverManager.cleanup();

        logger.info("Reports available at: target/cucumber-reports/");
        logger.info("Screenshots available at: target/screenshots/");
    }

    // ========= UTILITIES =========

    private void takeScreenshot(Scenario scenario, String type) {
        try {
            driver = DriverManager.getDriver();

            if (driver != null) {
                byte[] screenshot =
                        ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

                scenario.attach(screenshot, "image/png",
                        scenario.getName() + " - " + type);

                saveScreenshotToFile(screenshot, scenario.getName(), type);
                logger.info("Screenshot captured ({})", type);
            }
        } catch (Exception e) {
            logger.error("Screenshot failed: {}", e.getMessage());
        }
    }

    private void saveScreenshotToFile(byte[] screenshot, String scenarioName, String type) {
        try {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            String safeName = scenarioName.replaceAll("[^a-zA-Z0-9]", "_");
            String filePath = String.format(
                    "target/screenshots/%s_%s_%s.png",
                    safeName, type, timestamp
            );

            Files.write(Paths.get(filePath), screenshot);
        } catch (IOException e) {
            logger.error("Error saving screenshot: {}", e.getMessage());
        }
    }

    private void logBrowserConsoleErrors() {
        try {
            logger.info("Browser console log check skipped (UI-only)");
        } catch (Exception e) {
            logger.warn("Console log retrieval failed: {}", e.getMessage());
        }
    }

    private static void createReportDirectories() {
        String[] dirs = {
                "target/cucumber-reports",
                "target/screenshots",
                "target/logs"
        };

        for (String dir : dirs) {
            File d = new File(dir);
            if (!d.exists()) {
                d.mkdirs();
            }
        }
    }

    private static void generateFinalReport() {
        logger.info("\n📊 Final report generated:");
        logger.info("   HTML : target/cucumber-reports/cucumber.html");
        logger.info("   JSON : target/cucumber-reports/cucumber.json");
    }
}