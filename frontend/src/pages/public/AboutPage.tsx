import {t} from "../../types/translations.ts";

export default function AboutPage() {

    return (
        <>
            <section>
                <h2>{t("Worum geht es?")}</h2>
                <p>{t("Jede Batterie hat eine Geschichte: woraus sie besteht, wie viel CO₂ bei ihrer Herstellung entstanden ist, wie man sie sicher zerlegt und was am Ende mit ihr passiert. Der digitale Batteriepass macht diese Informationen für jede einzelne Batterie abrufbar, einfach per QR-Code.")}</p>

                <p> {t("Grundlage ist die")} <a href="https://eur-lex.europa.eu/eli/reg/2023/1542/oj" target="_blank"
                                                rel="noopener noreferrer">{t("EU-Batterieverordnung (EU) 2023/1542")}</a>{t(". Ab dem 18. Februar 2027 brauchen unter anderem Batterien für Elektrofahrzeuge, Industriebatterien mit mehr als 2 kWh und Batterien für leichte Verkehrsmittel wie E-Bikes einen digitalen Pass.")}
                </p>

                <h2>{t("So funktioniert es")}</h2>
                <ul>
                    <li>
                        {t("Hersteller legen ein Batteriemodell mit den technischen Daten an. Ein Datenblatt (PDF) kann hochgeladen werden, und eine KI schlägt die passenden Werte vor. Der Hersteller prüft und bestätigt jeden Vorschlag.")}
                    </li>
                    <li>{t("Für jede einzelne Batterie entsteht ein eigener Pass mit Seriennummer. Ist der Pass vollständig, wird er veröffentlicht und bekommt einen QR-Code.")}
                    </li>
                    <li>{t("Wer den QR-Code scannt oder die Pass-Nummer eingibt, sieht den Pass. Ändert sich der Zustand der Batterie, etwa wenn sie als Abfall gemeldet wird, steht das in ihrer Historie.")}
                    </li>
                </ul>

                <h2>{t("Wer sieht was?")}</h2>
                <table>
                    <thead>
                    <tr>
                        <th>{t("Rolle")}</th>
                        <th>{t("Sichtbare Angaben")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr>
                        <td>{t("Öffentlichkeit")}</td>
                        <td>{t("Chemie, Kapazität, CO₂-Fußabdruck, Recyclinganteil, Herstellungsdatum, Status und Historie")}
                        </td>
                    </tr>
                    <tr>
                        <td>Recycler</td>
                        <td>{t("zusätzlich Zusammensetzung, Demontageanleitung, Sicherheitshinweise und Herstellungsort; können eine Batterie als Abfall melden")}
                        </td>
                    </tr>
                    <tr>
                        <td>{t("Aufbereiter/Umnutzer")}</td>
                        <td>{t("zusätzlich Zusammensetzung, Demontageanleitung, Sicherheitshinweise und Herstellungsort; können einen Folgepass anlegen")}
                        </td>
                    </tr>
                    <tr>
                        <td>{t("Behörde")}</td>
                        <td>{t("alle Angaben, zusätzlich Prüfberichte")}</td>
                    </tr>
                    </tbody>
                </table>
            </section>
        </>
    );
}
