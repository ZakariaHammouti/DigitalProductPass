package org.dpp.e2e.steps;

import io.cucumber.java.de.Angenommen;
import io.cucumber.java.de.Dann;
import io.cucumber.java.de.Wenn;
import org.dpp.e2e.pages.LoginPage;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LoginPageSteps {
    private LoginPage loginPage;

    @Angenommen("ich bin auf der Login-Seite")
    public void openLoginPage() {
        loginPage = new LoginPage(Browser.driver);
        loginPage.open();
    }

    @Wenn("ich mich mit dem Benutzernamen {string} und dem Passwort {string} anmelde")
    public void login(String username, String password) {
        loginPage.login(username, password);
    }

    @Dann("sehe ich die Fehlermeldung {string}")
    public void checkErrorMessage(String expectedMessage) {
        assertEquals(expectedMessage, loginPage.getErrorMessage());
    }

    @Wenn("ich den Benutzernamen {string} und das Passwort {string} eingebe")
    public void enterCredentials(String username, String password) {
        loginPage.enterCredentials(username, password);
    }

    @Dann("ist das Passwort verdeckt")
    public void checkPasswordIsHidden() {
        assertEquals("password", loginPage.getPasswordFieldType());
    }

}
