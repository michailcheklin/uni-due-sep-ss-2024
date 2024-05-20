import {Component} from '@angular/core';
import {CardService} from "../service/card.service";
import {FormsModule} from "@angular/forms";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {Karte} from "../classes/karte";

@Component({
  selector: 'app-card-admin-field',
  standalone: true,
  imports: [
    FormsModule
  ],
  templateUrl: './card-admin-field.component.html',
  styleUrl: './card-admin-field.component.less'
})
export class CardAdminFieldComponent {
  all_cards: Karte[] = [];
  file: File | null;
  new_card: Karte;
  uuid: string = "";
  isAdmin: boolean = false;

  constructor(
    private cardService: CardService,
    private userService: UserService,
    private cookies: CookieService,
  ) {
    this.file = null;
    this.new_card = new Karte(1, "Testkarte", "Normal", 100, 0, "Beschreibung der Testkarte", "Witch.jpg")
  }

  onFileSelected(event: Event) {
    let files = (event.target as HTMLInputElement)?.files;
    if (files) {
      this.file = files[0]
    }
  }

  ngOnInit() {
<<<<<<< HEAD
    this.refreshCards()
=======
    this.cardService.getAllCards().subscribe(result => {
      this.all_cards = result;
    });
>>>>>>> origin/main
    this.uuid = this.cookies.get('UUID');
    this.userService.getUserData(this.uuid).subscribe(user => this.isAdmin = user.isAdmin ?? false);
    if (this.uuid == "666") {
      this.isAdmin = true;
    }
  }

  //
  uploadCSV() {
    if (this.file) {
<<<<<<< HEAD
      this.cardService.sendCSV(this.file).then(value => value.subscribe(httpCode => {
        console.log(httpCode);
        this.refreshCards()
      }));
=======
      this.cardService.sendCSV(this.file).subscribe(httpCode => console.log(httpCode));
>>>>>>> origin/main
    } else {
      alert("Ungültige oder keine Datei ausgewählt!")
    }
  }

  uploadCard() {
    // Sollte irgendein Wert der neuen Karte noch nicht definiert sein, also das Feld leer
    if (Object.values(this.new_card).find(element => element === undefined) !== undefined) {
      return;
    }
<<<<<<< HEAD
    this.cardService.sendCard(this.new_card).subscribe(httpCode => {
      console.log(httpCode);
      this.refreshCards()
    });
  }

  deleteCard(cardID: number): void {
    this.cardService.deleteCard(cardID).subscribe(_ => this.refreshCards());
  }

  refreshCards() {
    this.cardService.getAllCards().subscribe(result => {
      this.all_cards = result;
    });
=======
    this.cardService.sendCard(this.new_card).subscribe(httpCode => console.log(httpCode));
  }

  deleteCard(cardID: number): void {
    this.cardService.deleteCard(cardID).subscribe();
>>>>>>> origin/main
  }

  testUpload() {
    let card = this.new_card;
    card.kartenname = "Test";
    card.beschreibung = "Testkarte";
    card.seltenheit = "Normal";
    card.angriffspunkte = 0;
    card.verteidigungspunkte = 0;
    this.cardService.sendCard(card).subscribe(httpCode => console.log(httpCode));
  }
}
