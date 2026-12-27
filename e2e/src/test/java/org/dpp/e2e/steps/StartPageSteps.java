package org.dpp.e2e.steps;

import io.cucumber.java.de.Dann;
import io.cucumber.java.de.Wenn;
import org.dpp.e2e.pages.StartPage;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StartPageSteps {

    private StartPage startPage;

    @Wenn("ich die Startseite öffne")
    public void openStartPage() {
        startPage = new StartPage(Browser.driver);
        startPage.open();
    }

    @Dann("sehe ich die Überschrift {string}")
    public void checkHeading(String expectedHeading) {
        assertEquals(expectedHeading, startPage.getHeading());

    }
}
