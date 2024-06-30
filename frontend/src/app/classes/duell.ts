import { Karte } from "./karte";

export class Duell {
    duellId: number = -1;
    benutzerA: String = "";
    benutzerB: String = "";
    winner: String = "";
    loser: String = "";
    lifePointsA: number = 0;
    lifePointsB: number = 0;
    isRunning: boolean = false;
    benutzerASpielfeld: Karte[] = [];
    benutzerBSpielfeld: Karte[] = [];
    benutzerAHand: Karte[] = [];
    benutzerBHand: Karte[] = [];
    benutzerADeck: Karte[] = [];
    benutzerBDeck: Karte[] = [];
}
