// Wörterbuch: links der deutsche Text, rechts die englische Übersetzung.
// Fehlt ein Text, wird er auf Deutsch angezeigt.
const english: Record<string, string> = {
    // Menü und Kopfbereich
    "Startseite": "Home",
    "Modelle": "Models",
    "Neues Modell": "New model",
    "Pässe": "Passports",
    "Anträge": "Applications",
    "Behörden": "Authorities",
    "Benutzer": "Users",
    "Protokoll": "Activity log",
    "Mein Profil": "My profile",
    "Über den Batteriepass": "About the battery passport",
    "Anmelden": "Log in",
    "Abmelden": "Log out",
    "Registrieren": "Register",
    "Angemeldet als": "Logged in as",
    "Abmelden fehlgeschlagen. Bitte erneut versuchen.": "Logout failed. Please try again.",
    "Dunkel": "Dark",
    "Hell": "Light",

    // Wörter, die auf mehreren Seiten vorkommen
    "Lade...": "Loading...",
    "Fehler beim Laden": "Loading failed",
    "Abbrechen": "Cancel",
    "Speichern": "Save",
    "Löschen": "Delete",
    "Bearbeiten": "Edit",
    "Anzeigen": "View",
    "Schließen": "Close",
    "Zurück": "Back",
    "Alle": "All",
    "Aktion": "Action",
    "Aktionen": "Actions",
    "Datum": "Date",
    "Benutzername": "Username",
    "Passwort": "Password",
    "E-Mail": "Email",
    "Firma": "Company",
    "Rolle": "Role",
    "Seriennummer": "Serial number",
    "Modellname": "Model name",
    "Zuletzt geändert": "Last modified",
    "Kontostatus": "Account status",
    "Verifizierung": "Verification",

    // Rollen, Zustände und Ereignisse (labels.ts)
    "Hersteller": "Manufacturer",
    "Aufbereiter/Umnutzer": "Refurbisher/Repurposer",
    "Behörde": "Authority",
    "Aufbereitet": "Refurbished",
    "Umgenutzt": "Repurposed",
    "Abfall": "Waste",
    "Angelegt": "Created",
    "Veröffentlicht": "Published",
    "Als Abfall gemeldet": "Reported as waste",
    "Unvollständig": "Incomplete",
    "Entwurf": "Draft",
    "Verifiziert": "Verified",
    "Nicht verifiziert": "Not verified",
    "Aktiv": "Active",
    "Ausstehend": "Pending",
    "Abgelehnt": "Rejected",
    "Gesperrt": "Locked",
    " gültig": "valid",
    "ungültig": "invalid",
    "VIES nicht erreichbar": "VIES not available",
    "Antrag abgelehnt": "Application rejected",
    "Konto gesperrt": "Account locked",
    "Konto entsperrt": "Account unlocked",
    "Behörde angelegt": "Authority created",
    "Aktivierungscode erzeugt": "Activation code created",
    "Batterie": "Battery",

    // Felder aus dem Batterie-Template
    "Chemie": "Chemistry",
    "Kapazität (kWh)": "Capacity (kWh)",
    "CO₂-Fußabdruck (kg/kWh)": "Carbon footprint (kg CO₂/kWh)",
    "Recyclinganteil (%)": "Recycled content (%)",
    "Demontageanleitung": "Dismantling instructions",
    "Sicherheitshinweise": "Safety instructions",
    "Detaillierte Zusammensetzung": "Detailed composition",
    "Herstellungsdatum": "Manufacturing date",
    "Herstellungsort": "Manufacturing place",
    "Prüfberichte": "Test reports",

    // Felder aus den Templates für Textil, Reifen und Möbel
    "Material": "Material",
    "CO₂-Fußabdruck (kg)": "Carbon footprint (kg)",
    "Pflegehinweise": "Care instructions",
    "Recyclinghinweise": "Recycling instructions",
    "Reifengröße": "Tire size",
    "Kraftstoffeffizienzklasse": "Fuel efficiency class",
    "Nasshaftungsklasse": "Wet grip class",
    "Rollgeräusch (dB)": "Rolling noise (dB)",
    "Maße": "Dimensions",

    // Öffentliche Startseite und Passsuche
    "Digitaler Produkt-Pass": "Digital Product Passport",
    "Pass-ID": "Passport ID",
    "Pass anzeigen": "View passport",

    // Über den Batteriepass
    "Worum geht es?": "What is it about?",
    "Jede Batterie hat eine Geschichte: woraus sie besteht, wie viel CO₂ bei ihrer Herstellung entstanden ist, wie man sie sicher zerlegt und was am Ende mit ihr passiert. Der digitale Batteriepass macht diese Informationen für jede einzelne Batterie abrufbar, einfach per QR-Code.":
        "Every battery has a story: what it is made of, how much CO₂ its production caused, how to dismantle it safely and what happens to it in the end. The digital battery passport makes this information available for every single battery, simply by QR code.",
    "Grundlage ist die": "The legal basis is the",
    "EU-Batterieverordnung (EU) 2023/1542": "EU Batteries Regulation (EU) 2023/1542",
    ". Ab dem 18. Februar 2027 brauchen unter anderem Batterien für Elektrofahrzeuge, Industriebatterien mit mehr als 2 kWh und Batterien für leichte Verkehrsmittel wie E-Bikes einen digitalen Pass.":
        ". From 18 February 2027, batteries for electric vehicles, industrial batteries above 2 kWh and batteries for light means of transport such as e-bikes, among others, need a digital passport.",
    "So funktioniert es": "How it works",
    "Hersteller legen ein Batteriemodell mit den technischen Daten an. Ein Datenblatt (PDF) kann hochgeladen werden, und eine KI schlägt die passenden Werte vor. Der Hersteller prüft und bestätigt jeden Vorschlag.":
        "Manufacturers create a battery model with its technical data. A datasheet (PDF) can be uploaded, and an AI suggests the matching values. The manufacturer checks and confirms every suggestion.",
    "Für jede einzelne Batterie entsteht ein eigener Pass mit Seriennummer. Ist der Pass vollständig, wird er veröffentlicht und bekommt einen QR-Code.":
        "Every single battery gets its own passport with a serial number. Once the passport is complete, it is published and gets a QR code.",
    "Wer den QR-Code scannt oder die Pass-Nummer eingibt, sieht den Pass. Ändert sich der Zustand der Batterie, etwa wenn sie als Abfall gemeldet wird, steht das in ihrer Historie.":
        "Anyone who scans the QR code or enters the passport number can see the passport. If the state of the battery changes, for example when it is reported as waste, this is shown in its history.",
    "Wer sieht was?": "Who can see what?",
    "Sichtbare Angaben": "Visible information",
    "Öffentlichkeit": "Public",
    "Chemie, Kapazität, CO₂-Fußabdruck, Recyclinganteil, Herstellungsdatum, Status und Historie":
        "Chemistry, capacity, carbon footprint, recycled content, manufacturing date, status and history",
    "zusätzlich Zusammensetzung, Demontageanleitung, Sicherheitshinweise und Herstellungsort; können eine Batterie als Abfall melden":
        "additionally composition, dismantling instructions, safety instructions and manufacturing place; can report a battery as waste",
    "zusätzlich Zusammensetzung, Demontageanleitung, Sicherheitshinweise und Herstellungsort; können einen Folgepass anlegen":
        "additionally composition, dismantling instructions, safety instructions and manufacturing place; can create a follow-up passport",
    "alle Angaben, zusätzlich Prüfberichte": "all information, including test reports",

    // Passansicht
    "Lade Pass …": "Loading passport …",
    "geprüft": "verified",
    "Abfall melden": "Report as waste",
    "Als JSON herunterladen": "Download as JSON",
    "Passdaten": "Passport data",
    "Historie": "History",
    "Fehler beim Abfall melden": "Reporting as waste failed",
    "Pass wirklich als Abfall melden? Das kann nicht rückgängig gemacht werden":
        "Really report this passport as waste? This cannot be undone",

    // Anmelden
    "Fehler beim Login": "Login failed",
    "Aktivierung fehlgeschlagen": "Activation failed",
    "Du hast einen Aktivierungscode per Brief erhalten? Gib ihn hier ein.":
        "Did you receive an activation code by letter? Enter it here.",
    "Aktivierungscode": "Activation code",
    "Konto aktivieren": "Activate account",
    "Passwort vergessen?": "Forgot your password?",
    "Zurück zur Startseite": "Back to home",

    // Registrieren
    "Bitte eine Rolle wählen": "Please choose a role",
    "Bitte Rolle wählen": "Please choose a role",
    "Fehler beim Registrieren": "Registration failed",
    "Antrag eingegangen": "Application received",
    "Zur Startseite": "Go to home",
    "Dein Antrag wird geprüft. Sobald ein Admin ihn freigibt, kannst du dich anmelden.":
        "Your application is being checked. You can log in as soon as an admin approves it.",
    "USt-IdNr.": "VAT ID",
    "Handelsregisternummer": "Commercial register number",
    "Registergericht": "Register court",
    "EAR-Nummer": "EAR number",
    "E-Mail-Adresse ist ungültig": "Email address is invalid",

    // Passwort und Profil
    "Passwort vergessen": "Forgot password",
    "Code anfordern": "Request code",
    "Neuen Code anfordern": "Request new code",
    "Falls ein Konto existiert, wurde ein Code gesendet. Er gilt 15 Minuten.":
        "If an account exists, a code has been sent. It is valid for 15 minutes.",
    "Aktuelles Passwort": "Current password",
    "Neues Passwort": "New password",
    "Neues Passwort wiederholen": "Repeat new password",
    "Passwort speichern": "Save password",
    "Passwort ändern": "Change password",
    "Passwort wurde geändert": "Password has been changed",
    "Passwort geändert. Du kannst dich jetzt anmelden.": "Password changed. You can log in now.",
    "Zurück zur Anmeldeseite": "Back to login",
    "Passwörter stimmen nicht überein": "Passwords do not match",
    "Passwort konnte nicht geändert werden": "Password could not be changed",
    "Fehler beim Passwort anfordern": "Requesting the code failed",
    "Fehler beim Zurücksetzen des Passwortes": "Resetting the password failed",
    "Bitte ändere dein Startpasswort, um vollen Zugriff zu haben.":
        "Please change your initial password to get full access.",
    "dein Profil": "Your profile",
    "Zurück zum Profil": "Back to profile",

    // Hersteller: Übersicht
    "Hersteller-Bereich": "Manufacturer area",
    "Willkommen": "Welcome",
    "Daten konnten nicht geladen werden": "Data could not be loaded",
    "Meine Modelle": "My models",
    "Meine Pässe": "My passports",
    "Übersicht": "Overview",
    "Anzahl": "Number",
    "Pässe gesamt": "Passports in total",

    // Hersteller: Modelle
    "Lade Modell …": "Loading model …",
    "Lade Modelle …": "Loading models …",
    "Keine Modelle vorhanden": "No models yet",
    "Keine Modelle gefunden": "No models found",
    "Modelle konnten nicht geladen werden": "Models could not be loaded",
    "Modell konnte nicht gelöscht werden": "Model could not be deleted",
    "Modell {name} wirklich löschen? Das kann nicht rückgängig gemacht werden.":
        "Really delete model {name}? This cannot be undone.",
    "Produktart": "Product type",
    "Neuer Pass": "New passport",
    "Neues Modell erstellen": "Create new model",
    "Modell erstellen": "Create model",
    "Modell erstellt": "Model created",
    "Das Modell wurde erfolgreich erstellt": "The model was created successfully",
    "Pass für dieses Modell anlegen": "Create passport for this model",
    "Zu meinen Modellen": "Go to my models",
    "Fehler beim Erstellen des Modells": "Creating the model failed",
    "Datenblatt (PDF)": "Datasheet (PDF)",
    "Datenblatt wird ausgewertet …": "Reading datasheet …",
    "Vorschläge aus Datenblatt": "Suggestions from datasheet",
    "Fehler beim Auswerten des Datenblatts": "Reading the datasheet failed",
    "Vorschlag": "Suggestion",
    "übernehmen": "accept",
    "Modell anzeigen": "View model",
    "Modell bearbeiten": "Edit model",
    "Modell {name} wurde gespeichert": "Model {name} has been saved",
    "Fehler beim Bearbeiten des Modells": "Editing the model failed",

    // Hersteller: Pässe
    "Lade Pässe …": "Loading passports …",
    "Keine Pässe vorhanden": "No passports yet",
    "Keine Pässe gefunden": "No passports found",
    "Pässe konnten nicht geladen werden": "Passports could not be loaded",
    "Pass konnte nicht gelöscht werden": "Passport could not be deleted",
    "Pass {name} wirklich löschen? Das kann nicht rückgängig gemacht werden.":
        "Really delete passport {name}? This cannot be undone.",
    "Neuer Pass für {name}": "New passport for {name}",
    "Pass {name} wurde angelegt": "Passport {name} has been created",
    "Pass {name} wurde gespeichert": "Passport {name} has been saved",
    "Fehler beim Anlegen des Passes": "Creating the passport failed",
    "Mehrere Pässe importieren": "Import several passports",
    "CSV-Datei mit einer Zeile pro Produkt": "CSV file with one row per product",
    "Importieren": "Import",
    "{count} Pässe wurden angelegt.": "{count} passports have been created.",
    "Fehler beim Importieren": "Import failed",
    "Pass bearbeiten": "Edit passport",
    "Zu meinen Pässen": "Go to my passports",
    "Zustand": "State",
    "Prüfung konnte nicht geladen werden": "Check could not be loaded",
    "Fehler beim Veröffentlichen": "Publishing failed",
    "Fehler beim Bearbeiten des Passes": "Editing the passport failed",
    "Pass wurde veröffentlicht und kann nicht mehr bearbeitet werden.":
        "The passport has been published and can no longer be edited.",
    "Veröffentlichen": "Publish",
    "QR-Code herunterladen": "Download QR code",
    "(im Modell ausfüllen)": "(fill in at the model)",
    "Achtung: Ungespeicherte Änderungen am Pass gehen beim Verlassen der Seite verloren":
        "Attention: Unsaved changes to the passport are lost when you leave the page",
    "Pass wirklich veröffentlichen? Danach können Pass und Modell nicht mehr bearbeitet werden.":
        "Really publish this passport? After that, the passport and the model can no longer be edited.",

    // Admin: Anträge
    "Admin-Bereich": "Admin area",
    "Wähle einen Bereich aus der Navigation.": "Choose an area from the navigation.",
    "Offene Anträge": "Open applications",
    "Lade Anträge …": "Loading applications …",
    "Keine offenen Anträge": "No open applications",
    "Keine Anträge gefunden": "No applications found",
    "Handelsregister": "Commercial register",
    "Prüfen": "Check",
    "Ablehnen": "Reject",
    "Server nicht erreichbar": "Server not available",
    "Antrag von {name} konnte nicht abgelehnt werden": "Application from {name} could not be rejected",
    "Antrag von {name} ablehnen? Das Konto wird dabei gelöscht, Benutzername und E-Mail werden wieder frei.":
        "Reject the application from {name}? The account will be deleted, and the username and email become available again.",
    "Antrag prüfen": "Check application",
    "Bei VIES prüfen": "Check with VIES",
    "VIES öffnen": "Open VIES",
    "Handelsregister öffnen": "Open commercial register",
    "Unter „Normale Suche“ suchen und die Geschäftsanschrift für den Brief übernehmen.":
        "Search under “Normale Suche” and use the business address for the letter.",
    "EAR-Verzeichnis öffnen": "Open EAR register",
    "Im Verzeichnis der Batteriehersteller nach der Nummer oder dem Firmennamen suchen.":
        "Search the register of battery manufacturers for the number or the company name.",
    "5 Fehlversuche": "5 failed attempts",
    "Kein Code": "No code",
    "Code abgelaufen": "Code expired",
    "Gültig bis": "Valid until",
    "Achtung: 5 Fehlversuche. Erst nach Rücksprache mit dem Bewerber einen neuen Code erzeugen.":
        "Attention: 5 failed attempts. Only create a new code after talking to the applicant.",
    "Code erzeugen": "Create code",
    "Code konnte nicht erzeugt werden": "Code could not be created",
    "Nur jetzt sichtbar – bitte in den Brief übernehmen.": "Only visible now – please copy it into the letter.",

    // Admin: Benutzer, Behörden, Protokoll
    "Benutzerliste": "User list",
    "Lade Benutzer …": "Loading users …",
    "Keine Benutzer": "No users",
    "Keine Benutzer gefunden": "No users found",
    "Zuletzt angemeldet": "Last login",
    "Noch nie": "Never",
    "Sperren": "Lock",
    "Entsperren": "Unlock",
    "Fehler beim Sperren": "Locking failed",
    "Fehler beim Entsperren": "Unlocking failed",
    "Benutzer {name} wirklich sperren?": "Really lock user {name}?",
    "Behörde anlegen": "Create authority",
    "Behördenname": "Authority name",
    "Anlegen": "Create",
    "Behörde-Konto für {name} angelegt": "Authority account for {name} created",
    "Anmelden ist ab jetzt möglich": "Login is possible from now on",
    "Zur Admin-Seite": "Go to admin page",
    "Fehler beim Anlegen der Behörde": "Creating the authority failed",
    "Protokoll konnte nicht geladen werden": "Activity log could not be loaded",
    "Keine Aktionen": "No actions",

    // Meldungen vom Backend: allgemein
    "Es ist ein Fehler aufgetreten. Bitte versuche es später erneut.": "An error occurred. Please try again later.",
    "Eingaben sind ungültig": "Input is invalid",
    "Eintrag existiert bereits": "Entry already exists",
    "Eingabe ist zu lang": "Input is too long",
    "Nicht angemeldet": "Not logged in",
    "Keine Berechtigung": "No permission",
    "Datei zu groß (max. 5 MB)": "File too large (max. 5 MB)",

    // Meldungen vom Backend: Anmeldung und Konto
    "Benutzername oder Passwort falsch": "Wrong username or password",
    "Dein Konto wartet noch auf Freigabe": "Your account is still waiting for approval",
    "Dein Konto ist gesperrt oder wurde abgelehnt": "Your account is locked or was rejected",
    "Bitte zuerst das Passwort ändern": "Please change the password first",
    "Aktuelles Passwort ist falsch": "Current password is wrong",
    "Neues Passwort muss sich vom alten unterscheiden": "New password must be different from the old one",
    "Das Admin-Passwort wird über die Umgebungsvariable verwaltet":
        "The admin password is managed by the environment variable",
    "Code ist falsch oder abgelaufen": "Code is wrong or expired",
    "Aktivierungscode falsch": "Wrong activation code",
    "Kein gültiger Aktivierungscode – bitte beim Admin melden": "No valid activation code – please contact the admin",
    "Zu viele Fehlversuche – bitte beim Admin melden": "Too many failed attempts – please contact the admin",
    "Dieser Benutzername ist bereits vergeben": "This username is already taken",
    "Diese E-Mail ist bereits vergeben": "This email is already taken",
    "Registrierung nur als Hersteller, Recycler oder Aufbereiter/Umnutzer möglich":
        "Registration is only possible as manufacturer, recycler or refurbisher/repurposer",
    "EAR-Nummer ist für Hersteller Pflicht": "EAR number is required for manufacturers",
    "Benutzer nicht gefunden": "User not found",
    "Antrag wurde bereits bearbeitet": "Application has already been processed",
    "Ein Admin kann nicht gesperrt werden": "An admin cannot be locked",

    // Meldungen vom Backend: Eingabefelder
    "Benutzername darf nicht leer sein": "Username must not be empty",
    "Benutzername darf höchstens 50 Zeichen haben": "Username must not be longer than 50 characters",
    "E-Mail darf nicht leer sein": "Email must not be empty",
    "muss eine korrekt formatierte E-Mail-Adresse sein": "must be a valid email address",
    "Passwort darf nicht leer sein": "Password must not be empty",
    "Aktuelles Passwort darf nicht leer sein": "Current password must not be empty",
    "Neues Passwort darf nicht leer sein": "New password must not be empty",
    "Passwort ist zu lang": "Password is too long",
    "Passwort braucht mindestens 8 Zeichen, einen Groß- und einen Kleinbuchstaben, eine Ziffer und ein Sonderzeichen":
        "Password needs at least 8 characters, one uppercase and one lowercase letter, one digit and one special character",
    "Firma darf nicht leer sein": "Company must not be empty",
    "Behördenname darf nicht leer sein": "Authority name must not be empty",
    "Rolle darf nicht leer sein": "Role must not be empty",
    "USt-IdNr. darf nicht leer sein": "VAT ID must not be empty",
    "USt-IdNr. muss mit einem EU-Ländercode beginnen (z. B. DE123456789)":
        "VAT ID must start with an EU country code (e.g. DE123456789)",
    "Handelsregisternummer darf nicht leer sein": "Commercial register number must not be empty",
    "Registergericht darf nicht leer sein": "Register court must not be empty",
    "Aktivierungscode darf nicht leer sein": "Activation code must not be empty",
    "Code darf nicht leer sein": "Code must not be empty",
    "Modell darf nicht leer sein": "Model must not be empty",
    "Modellname darf nicht leer sein": "Model name must not be empty",
    "Produkttyp darf nicht leer sein": "Product type must not be empty",
    "Seriennummer darf nicht leer sein": "Serial number must not be empty",
    "Neue Verwendung darf nicht leer sein": "New usage must not be empty",
    "Daten dürfen nicht fehlen": "Data must not be missing",
    "Seriennummer darf höchstens 24 Zeichen lang sein": "Serial number must not be longer than 24 characters",

    // Meldungen vom Backend: Modelle und Pässe
    "Pass nicht gefunden": "Passport not found",
    "Pass ist noch nicht veröffentlicht": "Passport is not published yet",
    "Pass wurde bereits veröffentlicht": "Passport has already been published",
    "Pass ist unvollständig": "Passport is incomplete",
    "Statuswechsel nicht möglich": "Status change not possible",
    "Diese Seriennummer gibt es für dieses Modell bereits": "This serial number already exists for this model",
    "Produktmodell nicht gefunden": "Product model not found",
    "Produkttyp nicht gefunden": "Product type not found",
    "Es gibt bereits ein Modell mit diesem Namen": "There is already a model with this name",
    "Modell kann nicht gelöscht werden, weil es Pässe dazu gibt":
        "The model cannot be deleted because it has passports",
    "Modellbearbeitung nach Veröffentlichung der Pässe nicht möglich. Bitte erstelle ein neues Modell.":
        "The model cannot be edited after its passports have been published. Please create a new model.",
    "Unbekanntes Feld": "Unknown field",
    "Gehört nicht zum Modell": "Does not belong to the model",
    "Gehört nicht zum Pass": "Does not belong to the passport",
    "Muss eine Zahl sein": "Must be a number",
    "Muss zwischen 0 und 100 liegen": "Must be between 0 and 100",
    "Muss ein Datum sein (JJJJ-MM-TT)": "Must be a date (YYYY-MM-DD)",
    "Pflichtfeld fehlt": "Required field is missing",

    // Meldungen vom Backend: Datenblatt und CSV-Import
    "Datenblatt nicht gefunden": "Datasheet not found",
    "Datei ist kein lesbares PDF": "File is not a readable PDF",
    "KI-Vorschläge nicht verfügbar, bitte Felder von Hand ausfüllen":
        "AI suggestions not available, please fill in the fields by hand",
    "Keine Vorschläge im Datenblatt gefunden": "No suggestions found in the datasheet",
    "Datei ist keine lesbare CSV-Datei": "File is not a readable CSV file",
    "Datei enthält Fehler": "File contains errors",
    "Seriennummer kommt in der Datei doppelt vor": "Serial number appears twice in the file",
    "Seriennummer existiert bereits": "Serial number already exists",
    "Folgepass anlegen": "Create follow-up passport",
    "Neue Verwendung": "New usage",
    "Zum alten Pass": "Go to the old passport",
    "Zum neuen Pass": "Go to the new passport",
    "Dieses Produkt wurde aufbereitet.": "This product has been refurbished.",
    "Fehler beim Folgepass anlegen": "Creating the follow-up passport failed",
    "Der neue Pass wird sofort veröffentlicht und kann nicht mehr geändert werden.":
        "The new passport is published immediately and can no longer be changed.",
    "Produktgruppe": "Product group",
    "Textilien": "Textiles",
    "Reifen": "Tires",
    "Passwort wiederholen": "Repeat password",
    "Möbel": "Furniture",
    "Templates konnten nicht geladen werden": "Templates could not be loaded",
    "Nur JPG oder PNG bis 2 MB erlaubt": "Only JPG or PNG up to 2 MB allowed",
    "Bild nicht gefunden": "Image not found",
    "Foto (JPG oder PNG, max. 2 MB)": "Photo (JPG or PNG, max. 2 MB)",
    "Foto hochladen": "Upload photo",
    "Foto gespeichert": "Photo saved",
    "Fehler beim Hochladen des Fotos": "Uploading the photo failed",
};

export function t(text: string) {
    if (localStorage.getItem("language") !== "en") {
        return text;
    }
    // CSV-Import: "Zeile 3" und "Unbekannte Spalte: Farbe" enthalten eigene Werte
    if (text.startsWith("Zeile ")) {
        return text.replace("Zeile", "Row");
    }
    if (text.startsWith("Unbekannte Spalte: ")) {
        return text.replace("Unbekannte Spalte", "Unknown column");
    }
    return english[text] ?? text;
}
