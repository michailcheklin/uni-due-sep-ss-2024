import {Component} from '@angular/core';
import {DuellService} from "../service/duell.service";

@Component({
  selector: 'app-duell',
  standalone: true,
  imports: [],
  templateUrl: './duell.component.html',
  styleUrl: './duell.component.less'
})
export class DuellComponent {
  constructor(private webSS: DuellService) {
    this.webSS.CardSocket$.subscribe(msg => console.log(msg));
  }

  sendTestMessage(): void {
    this.webSS.webSocketSubject.next("Hallo Test")
  }
}
