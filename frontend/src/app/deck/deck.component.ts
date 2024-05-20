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
<<<<<<< HEAD
  imports: [CardGeneratorComponent, FormsModule],
=======
  imports: [CardGeneratorComponent, FormsModule, ],
>>>>>>> origin/main
  templateUrl: './deck.component.html',
  styleUrl: './deck.component.less'
})
export class DeckComponent implements OnInit {
  deck: Deck = new Deck();
<<<<<<< HEAD
  allCards: Karte[] = [];
=======
  allCards: Karte[] = [new Karte(1, "Test", "Selten", 0, 2, "3", "Witch.jpg"), new Karte(2, "Test2", "Legendär", 0, 2, "3", "Witch.jpg")];
>>>>>>> origin/main
  deckexists: boolean = false;
  uuid: string = "";
  selectedDeck: string = "1";
  deckname: string = "";
<<<<<<< HEAD
  deckIDs: string [] = [];
=======
  deckIDs: string[] = [];
>>>>>>> origin/main

  constructor(
    private deckService: DeckServiceService, private cardService: CardService, private cookies: CookieService
  ) {
  }

  ngOnInit(): void {
<<<<<<< HEAD
    this.uuid = this.cookies.get("UUID");
    this.refreshDecks();
    this.cardService.getAllCards().subscribe(cards => this.allCards = cards);
    
    
  }

  refreshDecks() {
    this.deckService.getFromUser(this.uuid).subscribe({next: ids => {
      this.deckIDs = ids;
      console.log(this.deckIDs);
    },
  error: err => {
    let i = 0;
    while (this.deckIDs.length < 3) {
      this.deckIDs.push(i.toString());
      i --;
    }
    this.getDeck(this.deckIDs[0]);
    console.log(err);
  },
  complete: () => {
    console.log(this.deckIDs,this.deckIDs.length);
    let i = 0;
      while (this.deckIDs.length < 3) {
        this.deckIDs.push(i.toString());
        i --;
      }
      this.getDeck(this.deckIDs[0]);
  }
  });
  }

  createDeck() {
    this.deckService.createDeck(this.deckname, this.uuid).subscribe(deck => {
      this.deck = deck;
      console.log(this.findIndexOf(this.deckIDs,this.selectedDeck))
      this.deckIDs[this.deckIDs.findIndex(index => this.selectedDeck == index)] = this.deck.id?.toString() ?? "";
      this.selectedDeck = this.deck.id?.toString() ?? "";
      console.log(this.deck,this.selectedDeck);
      this.deckexists = true;
      
      console.log(this.deckIDs)
      // this.deckIDs.push(this.deck.id?.toString() ?? "");
    });
    //this.getDeck(this.selectedDeck);
  }

  findIndexOf(array: string[], searchTerm: string) {
    for (let i = 0; i < array.length; i++) {
      console.log(i,array[i],searchTerm);
      if (array[i] == searchTerm) {
        return i
      }
    }
    return -1
  }

  deleteDeck() {
    this.deckService.deleteDeck(this.selectedDeck).subscribe(() => this.getDeck(this.selectedDeck));
  }

  getDeck(deckID: string) {
    this.selectedDeck = deckID;
    this.deckService.getDeck(deckID).subscribe({
      next: deck => {
        this.deck = deck;
        this.deckexists = true;
        console.log(this.deck);
=======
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
>>>>>>> origin/main
      },
      error: (err: HttpErrorResponse) => {
        if (err.status !== 0) {
          //console.log(err);
          this.deckexists = false;
        }

      }
    })
<<<<<<< HEAD
    console.log(this.selectedDeck);
    


=======
>>>>>>> origin/main
    return;
  }

  addCard(cardID: string | undefined): void {
<<<<<<< HEAD
    if (cardID === undefined) {
      return;
    }
    this.deckService.addCard(this.selectedDeck, cardID).subscribe(() => this.getDeck(this.selectedDeck));
=======
    if(cardID ===undefined){
      return;
    }
    this.deckService.addCard(this.selectedDeck, cardID);
    this.getDeck(this.selectedDeck);
>>>>>>> origin/main
  }

  removeCard(cardID: string): void {
    if (cardID === undefined) {
      return;
    }
<<<<<<< HEAD
    this.deckService.removeCard(this.selectedDeck, cardID).subscribe(() => this.getDeck(this.selectedDeck));
=======
    this.deckService.removeCard(this.selectedDeck, cardID);
    this.getDeck(this.selectedDeck);
>>>>>>> origin/main
  }


}
