package org.umontpellier.m2info.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {
                "org.umontpellier.m2info.steps",
                "org.umontpellier.m2info.hooks"
        },
        plugin = {
                "pretty",
                "html:target/cucumber-reports/smoke-tests.html",
                "json:target/cucumber-reports/smoke-tests.json"
        },
        monochrome = true,
        tags = "@smoke",
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class SmokeTestRunner extends AbstractTestNGCucumberTests {
}
