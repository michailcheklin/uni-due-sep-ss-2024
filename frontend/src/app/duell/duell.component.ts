import { Component, Inject, Input, OnInit, booleanAttribute, numberAttribute } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DuellService } from "../service/duell.service";
import { DuellMessage, DuellMessageType } from "../classes/duell-message";
import { CookieService } from "ngx-cookie-service";
import { Karte } from "../classes/karte";
import { CardGeneratorComponent } from "../card-generator/card-generator.component";
import { MAT_DIALOG_DATA, MatDialog, MatDialogClose, MatDialogContent, MatDialogTitle, } from '@angular/material/dialog';
import { Deck } from "../classes/deck";
import { DeckServiceService } from "../service/deck-service.service";
import { DuelStatsService } from "../service/duel-stats.service";
import { Router } from "@angular/router";
import { LivestreamService } from '../service/livestream.service';
import { Duell } from '../classes/duell';

const TIMEOUT = 120;

@Component({
  selector: 'app-duell',
  standalone: true,
  imports: [
    CardGeneratorComponent, CommonModule
  ],
  templateUrl: './duell.component.html',
  styleUrl: './duell.component.less'
})
export class DuellComponent implements OnInit {
  public static readonly SCHLUESSEL_GEWINNSTATUS = 0;
  public static readonly SCHLUESSEL_SEP_COIN_BELOHNUNG = 1;
  public static readonly SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG = 2;
  public static readonly SCHLUESSEL_SCHADEN_VERURSACHT = 3;
  public static readonly SCHLUESSEL_LEGENDAERE_KARTEN_GESPIELT = 4;
  public static readonly SCHLUESSEL_SELTENE_KARTEN_GESPIELT = 5;
  public static readonly SCHLUESSEL_NORMALE_KARTEN_GESPIELT = 6;
  public static readonly SCHLUESSEL_LEGENDAERE_KARTEN_GEOPFERT = 7;
  public static readonly SCHLUESSEL_SELTENE_KARTEN_GEOPFERT = 8;
  public static readonly SCHLUESSEL_NORMALE_KARTEN_GEOPFERT = 9;

  uuid: string = "-1";
  sessionID: string = "-1"
  enemyHP: number = 50;
  ownHP: number = 50;
  turn = "-1";
  enemyCards: Karte[] = [] //[new Karte(1, "Testkarte1", "Selten", 10, 10, "Test", "")];
  ownCards: Karte[] = []//[new Karte(2, "Testkarte1", "Selten", 10, 10, "Test", "")];
  cardsOnHand: Karte[] = []
  @Input({ transform: numberAttribute }) duellID = -1;
  cardsSacrificed = 0;
  sacrificedCards: number[] = [];
  timer: number = TIMEOUT;
  timeInterval = setInterval(() => { }, 1000);
  cardDrawn: boolean = false;
  cardPlayed: boolean = false;
  hasAttacked: boolean = false;
  participants: number[] = []
  benutzerbuchstabenmapping: {[key:number]:string} = {"-1":"A", "-2":"B"};
  @Input({ transform: booleanAttribute }) isViewer: boolean = false;

  constructor(
    private duellService: DuellService,
    private cookies: CookieService,

    public dialog: MatDialog,
    private deckService: DeckServiceService,
    private livestreamService: LivestreamService,
    private duelstatsService: DuelStatsService, private router: Router) {
  }

  ngOnInit() {
    if (this.isViewer) {
      this.livestreamService.connect(this.duellID).subscribe(msg => this.handleLivestreamMessage(<DuellMessage>msg));
      this.timeInterval = setInterval(() => {
        if (this.timer > 0) {
          this.timer--;
        } else {
          console.log("Timer zuende")
          clearTimeout(this.timeInterval);
        }
      }, 1000)
      this.refreshPlayfield();
    }
    else {
      this.duellService.connect().subscribe(msg => this.handleMessage(<DuellMessage>msg));
      this.timeInterval = setInterval(() => {
        if (this.timer > 0) {
          this.timer--;
          if (this.timer == 10 && this.isMyTurn()) {
            console.log("Nur noch weniger als 10 Sekunden übrig")
          }
        } else {
          console.log("Timer zuende")
          clearTimeout(this.timeInterval);
          if (this.isMyTurn()) {
            this.forfeit()
          }
        }
      }, 1000)

      this.uuid = this.cookies.get("UUID");
      this.duellService.getRunningDuell(this.uuid).subscribe(response => {
        if (response == "false") {
          this.deckService.getFromUser(this.uuid).subscribe(decks => {
            this.dialog.open(DuellSelectDeckDialog, { data: decks, disableClose: true }).afterClosed().subscribe(deckID => {
              if (deckID == undefined) deckID = decks[0];
              this.duellService.sendSelectedDeck(this.uuid, deckID).subscribe(result => console.log(result));
            });
          });
        }
      })
      if (this.turn == "-1") {
        this.duellService.getTurn(this.uuid).subscribe(result => this.turn = String(result));
      };
      this.duellService.getDuell(this.uuid).subscribe(duell => {
        this.duellID = duell.duellId;
        this.refreshPlayfield();
      })
    }

    this.duellService.getParticipants(this.duellID).subscribe(
      (data:number[]) => {
        this.participants = data;
        this.benutzerbuchstabenmapping = {
          [data[0]]:"A",
          [data[1]]:"B",
        }



      }
    );

  }
  public handleLivestreamMessage(duellmsg: DuellMessage): void {
    duellmsg = duellmsg as DuellMessage;
    console.log(duellmsg);
    console.log(typeof duellmsg)
    switch (duellmsg.type) {
      case DuellMessageType.ATTACK_CARD:
      case DuellMessageType.ATTACK_PLAYER:
      case DuellMessageType.PLAY_CARD:
      case DuellMessageType.SACRIFICE_CARD:
      case DuellMessageType.END_TURN:
        this.refreshPlayfield()
        break;
      case DuellMessageType.FORFEIT:
        alert("Duell wurde beendet. Der Gewinner ist " + duellmsg.content)
        break;
      default:
        console.log("Did not refresh anything because:\n" + duellmsg.type + ": " + duellmsg.content);
    }
  }

  public handleMessage(msg: DuellMessage): void {
    console.log("Message received: ", msg);
    switch (msg.type) {
      case DuellMessageType.HELLO:
        this.sendMessage(DuellMessageType.HELLO, this.uuid);
        this.sessionID = msg.content;
        break;
      case DuellMessageType.END_TURN:
        this.timer = TIMEOUT;
        this.turn = msg.content;
        break;
      case DuellMessageType.DRAW_CARD:
        this.cardsOnHand.push(JSON.parse(msg.content))
        break;
      case DuellMessageType.PLAY_CARD:
        this.enemyCards.push(JSON.parse(msg.content))
        break;
      case DuellMessageType.ATTACK_CARD:
        const card: Karte = JSON.parse(msg.content);
        const indexInOwnArray = this.ownCards.findIndex(otherCard => otherCard.karteID === card.karteID);
        if (card.verteidigungspunkte < 0) {
          this.ownCards.splice(indexInOwnArray, 1);
        } else {
          this.ownCards[indexInOwnArray] = card;
        }
        break;
      case DuellMessageType.ATTACK_PLAYER:
        this.ownHP = JSON.parse(msg.content);
        break;
      case DuellMessageType.SACRIFICE_CARD:
        const enemyCard: Karte = JSON.parse(msg.content);
        this.enemyCards.splice(this.enemyCards.findIndex(anyCard => anyCard.karteID == enemyCard.karteID), 1);
        break;
      case DuellMessageType.FORFEIT:
        this.router.navigate(['/duel-stats/' + this.duellID]);
        break;
    }
  }

  playCard(cardID: number) {
    if (!this.isMyTurn() || this.isViewer) return;
    if (this.ownCards.length > 4) return;
    if (this.cardPlayed) return;
    let cardIndex = this.cardsOnHand.findIndex(card => card.karteID == cardID);
    let card = this.cardsOnHand[cardIndex];
    console.log(card)
    if (Karte.calculateRarity(card.seltenheit) > this.cardsSacrificed && card.seltenheit.toLowerCase() != "normal") {
      console.log("Es wurden zu wenig Karten für diese Seltenheitsstufe geopfert")
      return;
    }
    this.sendMessage(DuellMessageType.PLAY_CARD, { "cardID": cardID, "sacrificedCards": this.sacrificedCards });
    this.ownCards.push(card);
    this.cardsOnHand.splice(cardIndex, 1);
    this.cardPlayed = true;

    let schluessel = DuellComponent.SCHLUESSEL_NORMALE_KARTEN_GESPIELT;

    switch (card.seltenheit.toUpperCase()) {
      case "LEGENDAER":
        schluessel = DuellComponent.SCHLUESSEL_LEGENDAERE_KARTEN_GESPIELT;
        break;
      case "SELTEN":
        schluessel = DuellComponent.SCHLUESSEL_SELTENE_KARTEN_GESPIELT;
        break;
    }


    this.duellService.getParticipants(this.duellID).subscribe(
      (data:number[]) => {
        this.participants = data;
        this.benutzerbuchstabenmapping = {
          [data[0]]:"A",
          [data[1]]:"B",
        }

        let benutzerbuchstabe = this.benutzerbuchstabenmapping[+this.uuid];
        this.duelstatsService.updateDuelStats(this.duellID, benutzerbuchstabe, schluessel, 1).subscribe(
          response => {
            console.log("Update successful", response);
          },
          error => {
            console.error("Error updating duel stats", error);
          }
        );
      }
    );
  }

  drawCard() {
    if (!this.isMyTurn() || this.isViewer) return;
    if (this.cardDrawn) return;
    this.sendMessage(DuellMessageType.DRAW_CARD, "");
    this.cardDrawn = true;
  }

  attackCard(cardID: number) {
    if (!this.isMyTurn() || this.isViewer) return;
    if (this.hasAttacked) return;
    const dialogRef = this.dialog.open(DuellSelectCardDialog, { data: this.ownCards, disableClose: true })
    dialogRef.afterClosed().subscribe(result => {
      console.log(result);
      this.sendMessage(DuellMessageType.ATTACK_CARD, { "attackID": Number(result), "cardID": cardID })
      const index = this.enemyCards.findIndex(card => card.karteID == cardID);
      const card = this.enemyCards[index];
      card.verteidigungspunkte -= this.ownCards.find(card => card.karteID == Number(result))?.angriffspunkte ?? 0
      if (card.verteidigungspunkte < 0) this.enemyCards.splice(index, 1);
    })
    this.hasAttacked = true;
  }

  attackPlayer() {
    if (!this.isMyTurn() || this.isViewer) return;
    if (this.hasAttacked) return;
    const dialogRef = this.dialog.open(DuellSelectCardDialog, { data: this.ownCards, disableClose: true })
    dialogRef.afterClosed().subscribe(result => {
      console.log(result);
      this.sendMessage(DuellMessageType.ATTACK_PLAYER, { "cardID": Number(result) })
      let hoeheDesAngriffs: number = this.ownCards.find(card => card.karteID == result)?.angriffspunkte ?? 0;
      this.enemyHP -= hoeheDesAngriffs;

      this.duellService.getParticipants(this.duellID).subscribe(
        (data:number[]) => {
          this.participants = data;
          this.benutzerbuchstabenmapping = {
            [data[0]]:"A",
            [data[1]]:"B",
          }

          let benutzerbuchstabe = this.benutzerbuchstabenmapping[+this.uuid];
          this.duelstatsService.updateDuelStats(this.duellID, benutzerbuchstabe, DuellComponent.SCHLUESSEL_SCHADEN_VERURSACHT, hoeheDesAngriffs).subscribe(
            response => {
              console.log("Update successful", response);
            },
            error => {
              console.error("Error updating duel stats", error);
            }
          );
        }
      );


    })
    this.hasAttacked = true;
  }

  sacrificeCard(cardID: number) {
    if (!this.isMyTurn() || this.isViewer) return;
    if ((this.cardsSacrificed > 2)) return;
    console.log("Sacrificing Card")
    this.cardsSacrificed++;
    this.sacrificedCards.push(cardID)
    this.sendMessage(DuellMessageType.SACRIFICE_CARD, { "cardID": cardID });
    let cardIndex = this.ownCards.findIndex(card => card.karteID == cardID);

    let card = this.ownCards[cardIndex]

    let schluessel = DuellComponent.SCHLUESSEL_NORMALE_KARTEN_GEOPFERT;

    switch(card.seltenheit.toUpperCase()){
      case "LEGENDAER":
        schluessel = DuellComponent.SCHLUESSEL_LEGENDAERE_KARTEN_GEOPFERT;
        break;
      case "SELTEN":
        schluessel = DuellComponent.SCHLUESSEL_SELTENE_KARTEN_GEOPFERT;
        break;
    }
    this.duellService.getParticipants(this.duellID).subscribe(
      (data:number[]) => {
        this.participants = data;
        this.benutzerbuchstabenmapping = {
          [data[0]]:"A",
          [data[1]]:"B",
        }

        let benutzerbuchstabe = this.benutzerbuchstabenmapping[+this.uuid];
        this.duelstatsService.updateDuelStats(this.duellID, benutzerbuchstabe, schluessel, 1).subscribe(
          response => {
            console.log("Update successful", response);
          },
          error => {
            console.error("Error updating duel stats", error);
          }
        );
      }
    );

    this.ownCards.splice(cardIndex, 1);
    console.log(this.ownCards, cardIndex)
  }

  isMyTurn(): boolean {
    console.log("PlayerID of Turn: ", this.turn, "This PlayerID: ", this.uuid)
    return this.turn == this.uuid;
  }

  endTurn() {
    if (!this.isMyTurn() || this.isViewer) return;
    this.cardsSacrificed = 0;
    this.timer = 120;
    this.cardDrawn = false;
    this.cardPlayed = false;
    this.hasAttacked = false;
    this.sacrificedCards = [];
    this.sendMessage(DuellMessageType.END_TURN, { "player": this.uuid, "duellID": this.duellID })
  }

  endDuel() {
    if (this.timeInterval) {
      clearInterval(this.timeInterval);
    }

    this.router.navigate(['/duel-stats/' + this.duellID]);
    this.sendMessage(DuellMessageType.END_DUEL, { player: this.uuid, duellID: this.duellID });
    this.duellService.disconnect();
  }

  forfeit() {
    this.endDuel()
    this.sendMessage(DuellMessageType.FORFEIT, "")
  }

  refreshPlayfield() {
    console.log("Refreshing Playfield");
    this.duellService.getDuellById(this.duellID).subscribe(duell => {
      if (!this.isViewer) {
        if (+this.uuid == duell.benutzerB) {
          [duell.benutzerA, duell.benutzerB] = [duell.benutzerB, duell.benutzerA];
          [duell.benutzerADeck, duell.benutzerBDeck] = [duell.benutzerBDeck, duell.benutzerADeck];
          [duell.benutzerAHand, duell.benutzerBHand] = [duell.benutzerBHand, duell.benutzerAHand];
          [duell.benutzerASpielfeld, duell.benutzerBSpielfeld] = [duell.benutzerBSpielfeld, duell.benutzerASpielfeld];
          [duell.lifePointsA, duell.lifePointsB] = [duell.lifePointsB, duell.lifePointsA];
        }
      }
      this.refreshPlayfieldVariables(duell);
    })
  }

  refreshPlayfieldVariables(duell: Duell) {
    this.ownCards = duell.benutzerASpielfeld;
    this.enemyCards = duell.benutzerBSpielfeld;
    this.cardsOnHand = duell.benutzerAHand;
    this.ownHP = duell.lifePointsA;
    this.enemyHP = duell.lifePointsB;
  }


  sendMessage(type: DuellMessageType, msg: string | object) {
    const duellMsg = new DuellMessage(type, msg)
    console.log("Sending Message: ", duellMsg)
    this.duellService.sendMessage(duellMsg)
  }

  goLive() {
    this.livestreamService.startStream(this.duellID).subscribe()
  }



}

@Component({
  selector: 'duell-select-card-dialog',
  templateUrl: 'duell-select-card-dialog.html',
  styleUrl: 'duell.component.less',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, CardGeneratorComponent, MatDialogClose],
})
export class DuellSelectCardDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: Karte[]) {
  }
}

@Component({
  selector: 'duell-select-deck',
  templateUrl: 'duell-select-deck.html',
  styleUrl: 'duell.component.less',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, CardGeneratorComponent, MatDialogClose],
})
export class DuellSelectDeckDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: Deck[]) {
  }
}
