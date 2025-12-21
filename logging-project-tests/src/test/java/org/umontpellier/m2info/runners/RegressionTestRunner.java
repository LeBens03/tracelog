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
                "html:target/cucumber-reports/regression-tests.html",
                "json:target/cucumber-reports/regression-tests.json"
        },
        monochrome = true,
        tags = "@regression and not @wip",
        snippets = CucumberOptions.SnippetType.CAMELCASE
)
public class RegressionTestRunner extends AbstractTestNGCucumberTests {
}