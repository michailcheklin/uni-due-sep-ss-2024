import {Component, OnInit} from '@angular/core';
import {CardGeneratorComponent} from '../card-generator/card-generator.component';
import {DeckServiceService} from '../service/deck-service.service';
import {Deck} from '../classes/deck';
import {CardService} from '../service/card.service';
import {CookieService} from 'ngx-cookie-service';
import {FormsModule} from '@angular/forms';
import {HttpErrorResponse} from '@angular/common/http';
import {Karte} from "../classes/karte";

@Component({
  selector: 'app-deck',
  standalone: true,
  imports: [CardGeneratorComponent, FormsModule, ],
  templateUrl: './deck.component.html',
  styleUrl: './deck.component.less'
})
export class DeckComponent implements OnInit {
  deck: Deck = new Deck();
  allCards: Karte[] = [new Karte(1, "Test", "Selten", 0, 2, "3", "Witch.jpg"), new Karte(2, "Test2", "Legendär", 0, 2, "3", "Witch.jpg")];
  deckexists: boolean = false;
  uuid: string = "";
  selectedDeck: string = "1";
  deckname: string = "";
  deckIDs: string[] = [];

  constructor(
    private deckService: DeckServiceService, private cardService: CardService, private cookies: CookieService
  ) {
  }

  ngOnInit(): void {
    this.uuid=this.cookies.get("UUID");
    this.deckService.getFromUser(this.uuid).subscribe(ids => {
      while (ids.length < 3) {
        ids.push("NEW")
      }
      this.deckIDs = ids;
      console.log(this.deckIDs);
    });
    this.cardService.getAllCards().subscribe(cards => this.allCards = cards);
    this.getDeck(this.deckIDs[0]);
  }

  createDeck() {
    this.deckService.createDeck(this.deckname, this.uuid).subscribe();
    this.getDeck(this.selectedDeck);
  }

  deleteDeck() {
    this.deckService.deleteDeck(this.selectedDeck).subscribe();
    this.getDeck(this.selectedDeck);
  }
  getDeck(deckID: string)  {
    if (deckID == "NEW") {
      return;
    }
    this.selectedDeck=deckID;
    this.deckService.getDeck(deckID, this.uuid).subscribe({
      next: deck => {
        this.deck = deck;
        this.deckexists = true;
      },
      error: (err: HttpErrorResponse) => {
        if (err.status !== 0) {
          //console.log(err);
          this.deckexists = false;
        }

      }
    })
    return;
  }

  addCard(cardID: string | undefined): void {
    if(cardID ===undefined){
      return;
    }
    this.deckService.addCard(this.selectedDeck, cardID);
    this.getDeck(this.selectedDeck);
  }

  removeCard(cardID: string): void {
    if (cardID === undefined) {
      return;
    }
    this.deckService.removeCard(this.selectedDeck, cardID);
    this.getDeck(this.selectedDeck);
  }


}
