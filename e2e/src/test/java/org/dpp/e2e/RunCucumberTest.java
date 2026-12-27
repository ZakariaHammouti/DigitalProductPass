package org.dpp.e2e;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite //Das ist eine Sammlung von Tests, die JUnit starten soll.
@IncludeEngines("cucumber")//mit cucumber: JUnit soll dafür Cucumber benutzen.
@SelectClasspathResource("features")//mit features: In diesem Ordner liegen die Feature-Dateien.
@ConfigurationParameter(key = "cucumber.glue", value = "org.dpp.e2e.steps")
//für „Glue“ mit org.dpp.e2e.steps: Hier liegen die Step-Klassen.
public class RunCucumberTest {
}
