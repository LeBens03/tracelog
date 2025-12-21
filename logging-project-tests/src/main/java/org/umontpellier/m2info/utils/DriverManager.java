package org.umontpellier.m2info.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * WebDriver Manager - Singleton pattern for managing WebDriver instances
 * Handles driver initialization, configuration, and cleanup
 */
public class DriverManager {

    private static final Logger logger = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final Map<String, String> config = new HashMap<>();

    // Configuration keys
    private static final String BASE_URL = "base.url";
    private static final String BROWSER = "browser";
    private static final String IMPLICIT_WAIT = "implicit.wait";
    private static final String EXPLICIT_WAIT = "explicit.wait";
    private static final String PAGE_LOAD_TIMEOUT = "page.load.timeout";

    /**
     * Load configuration from properties file or system properties
     */
    public static void loadConfiguration() {
        config.put(BASE_URL, System.getProperty("base.url", "http://localhost:5174"));
        config.put(BROWSER, System.getProperty("browser", "firefox"));
        config.put(IMPLICIT_WAIT, System.getProperty("implicit.wait", "10"));
        config.put(EXPLICIT_WAIT, System.getProperty("explicit.wait", "20"));
        config.put(PAGE_LOAD_TIMEOUT, System.getProperty("page.load.timeout", "30"));

        logger.info("Configuration loaded: {}", config);
    }

    /**
     * Get or create WebDriver instance for current thread
     *
     * @return WebDriver instance
     */
    public static WebDriver getDriver() {
        if (driver.get() == null) {
            initializeDriver();
        }
        return driver.get();
    }

    /**
     * Initialize WebDriver based on browser configuration
     */
    public static void initializeDriver() {
        String browser = config.getOrDefault(BROWSER, "safari");

        logger.info("Initializing {} driver", browser);

        WebDriver webDriver = switch (browser.toLowerCase()) {
            case "chrome" -> createChromeDriver(false);
            case "chrome-headless" -> createChromeDriver(true);
            case "firefox" -> createFirefoxDriver(false);
            case "firefox-headless" -> createFirefoxDriver(true);
            default -> {
                logger.warn("Unknown browser: {}. Defaulting to Chrome", browser);
                yield createFirefoxDriver(false);
            }
        };

        // Set timeouts
        int implicitWait = Integer.parseInt(config.getOrDefault(IMPLICIT_WAIT, "10"));
        int pageLoadTimeout = Integer.parseInt(config.getOrDefault(PAGE_LOAD_TIMEOUT, "30"));

        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        webDriver.manage().window().maximize();

        driver.set(webDriver);
        logger.info("Driver initialized successfully");
    }

    /**
     * Create Chrome WebDriver instance
     *
     * @param headless run in headless mode
     * @return ChromeDriver instance
     */
    private static WebDriver createChromeDriver(boolean headless) {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        if (headless) {
            options.addArguments("--headless=new");
        }

        // Common Chrome options
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");

        // Disable automation flags
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        return new ChromeDriver(options);
    }

    /**
     * Create Firefox WebDriver instance
     *
     * @param headless run in headless mode
     * @return FirefoxDriver instance
     */
    private static WebDriver createFirefoxDriver(boolean headless) {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();

        if (headless) {
            options.addArguments("--headless");
        }

        options.addArguments("--width=1920");
        options.addArguments("--height=1080");

        return new FirefoxDriver(options);
    }

    /**
     * Quit WebDriver and remove from ThreadLocal
     */
    public static void quitDriver() {
        if (driver.get() != null) {
            logger.info("Quitting WebDriver");
            try {
                driver.get().quit();
            } catch (Exception e) {
                logger.error("Error while quitting driver: {}", e.getMessage());
            } finally {
                driver.remove();
            }
        }
    }

    /**
     * Get base URL from configuration
     *
     * @return base URL string
     */
    public static String getBaseUrl() {
        return config.getOrDefault(BASE_URL, "http://localhost:5174");
    }

    /**
     * Get explicit wait timeout
     *
     * @return timeout in seconds
     */
    public static int getExplicitWait() {
        return Integer.parseInt(config.getOrDefault(EXPLICIT_WAIT, "20"));
    }

    /**
     * Navigate to base URL
     */
    public static void navigateToBaseUrl() {
        getDriver().get(getBaseUrl());
        logger.info("Navigated to base URL: {}", getBaseUrl());
    }

    /**
     * Reset database via API call (for test data setup)
     */
    public static void resetDatabase() {
        logger.info("Resetting database...");
        String resetUrl = getBaseUrl() + "/api/reset-test-data";
        getDriver().get(resetUrl);
        logger.info("Database reset completed");
    }

    /**
     * Initialize API client for backend calls (placeholder)
     */
    public static void initializeApiClient() {
        logger.info("API client initialized");
    }

    /**
     * Check if debug mode is enabled
     *
     * @return true if debug mode is on
     */
    public static boolean isDebugMode() {
        return Boolean.parseBoolean(System.getProperty("debug", "false"));
    }

    /**
     * Log scenario start event
     *
     * @param scenarioName name of the scenario
     */
    public static void logScenarioStart(String scenarioName) {
        logger.info("▶️  Starting scenario: {}", scenarioName);
    }

    /**
     * Log scenario success event
     *
     * @param scenarioName name of the scenario
     */
    public static void logScenarioSuccess(String scenarioName) {
        logger.info("Scenario passed: {}", scenarioName);
    }

    /**
     * Log scenario failure event
     *
     * @param scenarioName name of the scenario
     * @param reason failure reason
     */
    public static void logScenarioFailure(String scenarioName, String reason) {
        logger.error("Scenario failed: {} - Reason: {}", scenarioName, reason);
    }

    /**
     * Cleanup resources
     */
    public static void cleanup() {
        logger.info("Performing cleanup...");
        quitDriver();
    }
}

