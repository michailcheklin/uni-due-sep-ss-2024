# Projektmappe

Die aktuellste Version der Projektmappe ist unter folgendem Link zu finden: [Projektmappe](https://docs.google.com/document/d/109HpytbThrLukJO15OG2yhk_yxIXg7RPACCgMRIwTaI/edit?usp=sharing)

## Run the whole project using Docker (using terminal commands)

* Clone this repository using `git clone https://git.uni-due.de/sep/sommersemester_2024/gruppe-m-p/gruppe-m.git`.
* Use `cd gruppe-m` to enter the cloned project.
* Use `docker compose up` to start the project.
* In your browser, go to `localhost:4200` to use the application.
* Use ctrl+C in the terminal to stop the components.

## Run a particular part using Docker (mainly for testing)

* Clone, enter the project (see above)
* Use `cd frontend` or `cd backend` to enter the directory you want to test.
* Use `docker build -t frontend-image .` or `docker build -t backend-image .` to build the docker image.
* For the frontend, use `docker run -p 4200:80 --name client --rm frontend-image` to run the image in a container (no confirmation in the terminal will be shown).
* For the backend, use `docker run -p 8080:8080 --name server --rm backend-image` to run the image in a container.
* Use ctrl+C in the terminal to stop the components.

## Run the frontend without Docker (for development)

* Clone, enter the project (see above)
* Use `ng s` to start the Angular application as a development server.
* In your browser, go to `localhost:4200` to use the application.

# Andere Notizen:

### Super Eingaben:
* Passwort: peppapig
* 2FA Code: 111111

### Endpunkte aus den Controllern für das Frontend

#### KarteController.java
* Karte erstellen
  * `/karte/create`
  * Parameter
    * kartenname : Text
    * seltenheit : Text der Form "normal", "selten", "legendaer" oder "legendär" case insensitive, wobei die letzten beiden Ä=AE berücksichtigen, case insensitive
    * angriffspunkte : Ganzzahl oder Text "Infinity" (mit großem i, da sonst Double.parseDouble("infinity") einen Fehler ausgibt)
    * verteidigungspunkte : Ganzzahl oder Text "Infinity" (mit großem i, da sonst Double.parseDouble("infinity") einen Fehler ausgibt)
    * kartenbeschreibung : Text
    * pfadZumBild: Text
* Karte löschen
  * `/karte/delete`
  * Parameter
    * karteID : Ganzzahl
* Karte anhand ID finden
  * `/karte/get`
  * Parameter
    * karteID : Ganzzahl
* Karten aus CSV generieren
  * `/karte/create-from-csv`
  * Parameter
    * pfadZurCSV : Text
* Alle in der Datenbank befindlichen Karten ausgeben
  * `/karte/get-all-cards`
  * Keine Parameter

#### Noch benötigte Endpunkte
* Benutzerprofil abfragen
* Benutzerprofil anlegen
* Freundesliste abfragen
* Freundesanfrage annehmen
* Freundesanfrage ablehnen
* Freund aus der Liste entfernen
* Deck abfragen
* Deck erstellen
* Deck bearbeiten
* Deck löschen