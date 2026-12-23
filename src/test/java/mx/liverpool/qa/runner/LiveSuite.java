package mx.liverpool.qa.runner;

import org.junit.platform.suite.api.*;
import static io.cucumber.junit.platform.engine.Constants.*;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key=GLUE_PROPERTY_NAME, value="mx.liverpool.qa.steps,mx.liverpool.qa.hooks")
@ConfigurationParameter(key=PLUGIN_PROPERTY_NAME, value="pretty,summary,html:target/cucumber.html,json:target/cucumber.json,junit:target/cucumber.xml")
public class LiveSuite {}
