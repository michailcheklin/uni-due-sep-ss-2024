import {Component, OnInit} from '@angular/core';
import {CardGeneratorComponent} from '../card-generator/card-generator.component';
import {DeckServiceService} from '../service/deck-service.service';
import {Deck} from '../classes/deck';
import {CardService} from '../service/card.service';
import {CookieService} from 'ngx-cookie-service';
import {FormsModule} from '@angular/forms';
import {HttpErrorResponse} from '@angular/common/http';
import {Karte} from "../classes/karte";
import { UserInternalInfoService } from '../service/user-internal-info.service';

@Component({
  selector: 'app-deck',
  standalone: true,
  imports: [CardGeneratorComponent, FormsModule],
  templateUrl: './deck.component.html',
  styleUrl: './deck.component.less'
})
export class DeckComponent implements OnInit {
  allCards: Karte[] = [];  // Aktualisiert, damit nur die Karten zurückgegeben sind, die ein Nutzer besitzt
  deckexists: boolean = false;
  uuid: string = "";
  selectedDeck: number = 0;
  deckname: string = "";
  decks: Deck[] = [];

  constructor(
    private deckService: DeckServiceService, 
    private cardService: CardService, 
    private cookies: CookieService,
    private internalInfo: UserInternalInfoService
    ) { }

  ngOnInit(): void {
    this.uuid = this.cookies.get("UUID");
    this.refreshDecks();
    this.internalInfo.getUserInternalInfo(this.uuid).pipe().subscribe(userInternalInfo => {
      this.allCards = userInternalInfo.collectedCards;
    });  
  }

  refreshDecks() {
    this.deckService.getFromUser(this.uuid).subscribe(decks => {
      this.decks = decks;
      this.selectDeck(0);
      console.log(this.decks);
    });
  }

  selectDeck(id:number) {
    this.selectedDeck = id;
    if (this.decks.length < this.selectedDeck + 1) {
      this.deckexists = false;
      return;
    }
    this.getDeck();
  }

  createDeck() {
    this.deckService.createDeck(this.deckname, this.uuid).subscribe(deck => {
      this.decks[this.selectedDeck] = deck;
      this.getDeck();
    });
  }

  deleteDeck() {
    this.deckService.deleteDeck(this.decks[this.selectedDeck].id).subscribe(() => this.getDeck());
  }

  getDeck() {
    let deckID = this.decks[this.selectedDeck].id
    if (deckID < 0) {
      return;
    }
    this.deckService.getDeck(deckID).subscribe({
      next: deck => {
        this.decks[this.selectedDeck] = deck;
        this.deckexists = true;
        console.log(this.decks[this.selectedDeck]);
      },
      error: (err: HttpErrorResponse) => {
        if (err.status !== 0) {
          //console.log(err);
          this.deckexists = false;
        }

      }
    })
    console.log(this.selectedDeck);
    


    return;
  }

  addCard(cardID: string | undefined): void {
    if (cardID === undefined) {
      console.log("kot");
      return;
    }
    this.deckService.addCard(this.decks[this.selectedDeck].id, cardID).subscribe(() => {
      this.getDeck();
      console.log(this.decks);
    });
    // console.log(this.decks[this.selectedDeck].cards.length);
  }

  removeCard(cardID: string): void {
    if (cardID === undefined) {
      return;
    }
    this.deckService.removeCard(this.decks[this.selectedDeck].id, cardID).subscribe(() => this.getDeck());
  }


}
