# Projektmappe

Die aktuellste Version der Projektmappe ist unter folgendem Link zu finden: [Projektmappe](https://docs.google.com/document/d/109HpytbThrLukJO15OG2yhk_yxIXg7RPACCgMRIwTaI/edit?usp=sharing)

# Frontend

## Run the project using Docker

* Clone this repository using `git clone https://git.uni-due.de/sep/sommersemester_2024/gruppe-m-p/gruppe-m.git` (OPTIONAL add ` -b frontend` or ` -b backend` to clone a specific branch).
* Use `cd gruppe-m` to enter the cloned project.
* Use `docker build -t frontend .` to build the docker image.
* Use `docker run -p 4200:80 --name client --rm frontend-image` to run the image in a container (no confirmation in the terminal will be shown).
* In your browser, go to `localhost:4200` to use the application.
* Use `docker kill client` **in another terminal window** to stop the execution of the container.

## Run the project without Docker (for development)

* Clone, enter the project (see above)
* Use `ng s` to start the Angular application as a development server.
* In your browser, go to `localhost:4200` to use the application.


## Development server

Run `ng serve` for a dev server. Navigate to `http://localhost:4200/`. The application will automatically reload if you change any of the source files.

## Code scaffolding

Run `ng generate component component-name` to generate a new component. You can also use `ng generate directive|pipe|service|class|guard|interface|enum|module`.

## Build

Run `ng build` to build the project. The build artifacts will be stored in the `dist/` directory.

## Running unit tests

Run `ng test` to execute the unit tests via [Karma](https://karma-runner.github.io).

## Running end-to-end tests

Run `ng e2e` to execute the end-to-end tests via a platform of your choice. To use this command, you need to first add a package that implements end-to-end testing capabilities.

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