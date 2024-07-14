export class DuellMessage {
  public type: DuellMessageType;
  public content: string;

  constructor(type: DuellMessageType, content: string|object) {
    this.type = type;
    if (typeof content === "object") {

      this.content = JSON.stringify(content)
    }
    else {
      this.content = content;
    }
  }
}

export enum DuellMessageType {
  // Als Kommentar die Struktur der gesendeten Nachricht, dann der empfangenen
  PLAY_CARD = "PLAY_CARD", // {cardID}
  DRAW_CARD = "DRAW_CARD",
  END_TURN = "END_TURN", //  {player: Spieler_der_den_Zug_beendet_hat, duellID} - {player: Spieler_der_als_nächstes_dran_ist}
  ATTACK_CARD = "ATTACK_CARD",
  ATTACK_PLAYER = "ATTACK_PLAYER",
  SACRIFICE_CARD = "SACRIFICE_CARD",
  HELLO = "HELLO", // sessionID,
  FORFEIT = "FORFEIT",
  DBG = "DBG",
  END_DUEL = "END_DUELL"
}
