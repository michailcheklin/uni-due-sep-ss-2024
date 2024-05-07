package com.example.backend.Datenbanken;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {
    public static void main(String[] args) {
        createUsersDatabase();
        createDecksDatabase();
    }

    public static void createUsersDatabase() {
        String url = "jdbc:h2:./usersDatabase";
        String user = "sa";
        String password = "";

        String sql = "CREATE TABLE IF NOT EXISTS Benutzer (" +
                "BenutzerID INT AUTO_INCREMENT PRIMARY KEY, " +
                "Nutzername VARCHAR(255) NOT NULL, " +
                "Passwort VARCHAR(255) NOT NULL, " +
                "Level INT NOT NULL" +
                ")";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            // Die Tabelle erstellen
            stmt.execute(sql);
            System.out.println("Die Benutzer-Tabelle wurde erfolgreich erstellt.");
        } catch (SQLException e) {
            System.out.println("Fehler beim Erstellen der Benutzer-Tabelle: " + e.getMessage());
        }
    }

    public static void createDecksDatabase() {
        String url = "jdbc:h2:./decksDatabase";
        String user = "sa";
        String password = "";

        String sql = "CREATE TABLE IF NOT EXISTS Decks (" +
                "DeckID INT AUTO_INCREMENT PRIMARY KEY, " +
                "BenutzerID INT NOT NULL, " +
                "Deckname VARCHAR(255) NOT NULL, " +
                "Karte1ID INT NOT NULL, " +
                "Karte2ID INT NOT NULL, " +
                "Karte3ID INT NOT NULL, " +
                "Karte4ID INT NOT NULL, " +
                "Karte5ID INT NOT NULL, " +
                "Karte6ID INT NOT NULL, " +
                "Karte7ID INT NOT NULL, " +
                "Karte8ID INT NOT NULL, " +
                "Karte9ID INT NOT NULL, " +
                "Karte10ID INT NOT NULL, " +
                "FOREIGN KEY (BenutzerID) REFERENCES Benutzer(BenutzerID), " +
                "FOREIGN KEY (Karte1ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte2ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte3ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte4ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte5ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte6ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte7ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte8ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte9ID) REFERENCES Karten(KartenID), " +
                "FOREIGN KEY (Karte10ID) REFERENCES Karten(KartenID)" +
                ")";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Statement stmt = conn.createStatement()) {
            // Die Tabelle erstellen
            stmt.execute(sql);
            System.out.println("Die Decks-Tabelle wurde erfolgreich erstellt.");
        } catch (SQLException e) {
            System.out.println("Fehler beim Erstellen der Decks-Tabelle: " + e.getMessage());
        }
    }
}
