# language: de
Funktionalität: Login

  Szenario: Anmelden mit falschem Passwort
    Angenommen ich bin auf der Login-Seite
    Wenn ich mich mit dem Benutzernamen "gibtsnicht" und dem Passwort "falsch" anmelde
    Dann sehe ich die Fehlermeldung "Benutzername oder Passwort falsch"


  Szenariogrundriss: Anmelden schlägt fehl, <fall>
    Angenommen ich bin auf der Login-Seite
    Wenn ich mich mit dem Benutzernamen "<benutzername>" und dem Passwort "<passwort>" anmelde
    Dann sehe ich die Fehlermeldung "Benutzername oder Passwort falsch"

    Beispiele:
      | fall                          | benutzername | passwort |
      | Passwort falsch               | musterfaden  | falsch   |
      | Passwort falsch, andere Firma | musterholz   | falsch   |


  Szenario: Passwort ist beim Eingeben verdeckt
    Angenommen ich bin auf der Login-Seite
    Wenn ich den Benutzernamen "gibtsnicht" und das Passwort "falsch" eingebe
    Dann ist das Passwort verdeckt
