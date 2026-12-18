package tr.edu.subu.bil002.runner;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * JUnit 5 koşucusu: {@code src/test/resources/features} altındaki tüm .feature dosyalarını çalıştırır.
 * HTML raporu: {@code target/cucumber-report/cucumber.html}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "tr.edu.subu.bil002.stepdefs,tr.edu.subu.bil002.support")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, summary, html:target/cucumber-report/cucumber.html, json:target/cucumber-report/cucumber.json")
public class CucumberTestRunner {
}
