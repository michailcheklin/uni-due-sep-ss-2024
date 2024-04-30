import {Component} from '@angular/core';
import {Card} from "../classes/Card";

@Component({
  selector: 'app-card-admin-field',
  standalone: true,
  imports: [],
  templateUrl: './card-admin-field.component.html',
  styleUrl: './card-admin-field.component.less'
})
export class CardAdminFieldComponent {
  cards: Card[] = [];
  file: File | null;

  constructor(
    // private cardService: CardService,
  ) {
    this.file = null;
  }

  onFileSelected(event: Event) {
    let files = (event.target as HTMLInputElement)?.files;
    if (files) {
      this.file = files[0]
    }
  }

  //
  uploadCSV() {
    if (this.file) {
      //   this.cardService.sendCSV(this.file).then(httpCode => console.log(httpCode));
    } else {
      alert("Ungültige oder keine Datei ausgewählt!")
    }
  }
}
