import {Karte} from "./karte";

export class Duell {
  duellId: number | undefined;
  benutzerA: number | undefined;
  benutzerB: number | undefined;
  winner: number | undefined;
  loser: number | undefined;
  lifePointsA: number | undefined;
  lifePointsB: number | undefined;
  turn: number | undefined;
  benutzerASpielfeld: Karte[];
  benutzerBSpielfeld: Karte[];
  benutzerAHand: Karte[];
  benutzerBHand: Karte[];
  benutzerADeck: Karte[];
  benutzerBDeck: Karte[];
  duellstatistikBenutzerA: number[];
  duellstatistikBenutzerB: number[];
  running: boolean | undefined;

  constructor(
    duellId?: number,
    benutzerA?: number,
    benutzerB?: number,
    winner?: number,
    loser?: number,
    lifePointsA?: number,
    lifePointsB?: number,
    turn?: number,
    benutzerASpielfeld: Karte[] = [],
    benutzerBSpielfeld: Karte[] = [],
    benutzerAHand: Karte[] = [],
    benutzerBHand: Karte[] = [],
    benutzerADeck: Karte[] = [],
    benutzerBDeck: Karte[] = [],
    duellstatistikBenutzerA: number[] = [],
    duellstatistikBenutzerB: number[] = [],
    running?: boolean
  ) {
    this.duellId = duellId;
    this.benutzerA = benutzerA;
    this.benutzerB = benutzerB;
    this.winner = winner;
    this.loser = loser;
    this.lifePointsA = lifePointsA;
    this.lifePointsB = lifePointsB;
    this.turn = turn;
    this.benutzerASpielfeld = benutzerASpielfeld;
    this.benutzerBSpielfeld = benutzerBSpielfeld;
    this.benutzerAHand = benutzerAHand;
    this.benutzerBHand = benutzerBHand;
    this.benutzerADeck = benutzerADeck;
    this.benutzerBDeck = benutzerBDeck;
    this.duellstatistikBenutzerA = duellstatistikBenutzerA;
    this.duellstatistikBenutzerB = duellstatistikBenutzerB;
    this.running = running;
  }
}


