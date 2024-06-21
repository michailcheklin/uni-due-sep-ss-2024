import { Component, OnInit } from '@angular/core';
import { UserInternalInfoService } from './../service/user-internal-info.service';
import { CookieService } from 'ngx-cookie-service';
import { ActivatedRoute } from '@angular/router';
import { Karte } from '../classes/karte';
import { CommonModule } from '@angular/common';
import { CardGeneratorComponent } from '../card-generator/card-generator.component';

@Component({
  selector: 'app-lootbox',
  templateUrl: './lootboxen.component.html',
  imports: [CommonModule, CardGeneratorComponent],
  standalone: true,
  styleUrls: ['./lootboxen.component.css']
})
export class LootboxenComponent implements OnInit {
  uuid: string = "";
  id: string = "";
  how_rich: number = -1;
  receivedCards: Karte[] = [];
  cardsImagesURL: String[] = [];
  isBoxThere: Boolean = false;
  boxes = {
    bronze: 0,
    silver: 0,
    gold: 0
  };

  constructor(
    private userInternalInfoService: UserInternalInfoService,
    private cookies: CookieService,
    private route: ActivatedRoute
  ) { }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.id = this.route.snapshot.paramMap.get('id') ?? this.uuid;
    this.fetchUserInternalInfo();
    
  }

  fetchUserInternalInfo(): void {
    this.userInternalInfoService.getUserInternalInfo(this.id).subscribe(userInternalInfo => {
      this.boxes.bronze = userInternalInfo.bronzeBoxes;
      this.boxes.silver = userInternalInfo.silverBoxes;
      this.boxes.gold = userInternalInfo.goldBoxes;
      this.updateButtonStates();
    });
  }

  buyBox(rarity: 'bronze' | 'silver' | 'gold'): void {
    this.userInternalInfoService.buyBox(this.id, rarity).subscribe(success => {
      if (success) {
        switch (rarity) {
          case 'bronze':
            this.boxes.bronze++;
            break;
          case 'silver':
            this.boxes.silver++;
            break;
          case 'gold':
            this.boxes.gold++;
            break;
        }
        this.updateButtonStates();
      } else {
        alert('Not enough coins!');
      }
    });
  }


  updateButtonStates(): void {
    const bronzeBtn = document.getElementById('bronze-btn');
    const silverBtn = document.getElementById('silver-btn');
    const goldBtn = document.getElementById('gold-btn');

    if (bronzeBtn) {
      bronzeBtn.style.backgroundColor = this.boxes.bronze > 0 ? 'rgb(178, 217, 229)' : 'grey';
      bronzeBtn.innerText = this.boxes.bronze > 0 ? `Open Bronze Box (${this.boxes.bronze})` : 'Keine Bronze Boxen vorhanden!';
    }

    if (silverBtn) {
      silverBtn.style.backgroundColor = this.boxes.silver > 0 ? 'rgb(178, 217, 229)' : 'grey';
      silverBtn.innerText = this.boxes.silver > 0 ? `Open Silver Box (${this.boxes.silver})` : 'Keine Silver Boxen vorhanden!';
    }

    if (goldBtn) {
      goldBtn.style.backgroundColor = this.boxes.gold > 0 ? 'rgb(178, 217, 229)' : 'grey';
      goldBtn.innerText = this.boxes.gold > 0 ? `Open Gold Box (${this.boxes.gold})` : 'Keine Gold Boxen vorhanden!';
    }
  }

  openBox(rarity: 'bronze' | 'silver' | 'gold'): void {
    switch (rarity) {
      case 'bronze':
        if (this.boxes.bronze > 0) {
          this.boxes.bronze--;
          this.isBoxThere = true;
        }
        break;
      case 'silver':
        if (this.boxes.silver > 0) {
          this.boxes.silver--;
          this.isBoxThere = true;
        }
        break;
      case 'gold':
        if (this.boxes.gold > 0) {
          this.boxes.gold--;
          this.isBoxThere = true;
        }
        break;
    }
    if (this.isBoxThere)
      {

        this.userInternalInfoService.updateBoxCount(this.id, this.boxes).subscribe(() => {
          this.updateButtonStates();
          const boxDisplay = document.getElementById('box-display');
          if (boxDisplay) {
            let boxColor;
    
            switch (rarity) {
              case 'bronze':
                boxColor = 'rgb(205, 127, 50)';
                break;
          case 'silver':
            boxColor = 'rgb(192, 192, 192)';
            break;
            case 'gold':
              boxColor = 'rgb(255, 215, 0)';
              break;
              default:
                boxColor = '#D8ECF3';
              }
              
              boxDisplay.style.backgroundColor = boxColor;
            }
          });
          
          this.receiveCards(rarity); // Trigger receiving 5 cards from the backend
        }
  }

  receiveCards(rarity: string): void {
    this.userInternalInfoService.receiveCards(this.id, rarity).subscribe(cards => {
      this.receivedCards = cards;
      console.log('Received cards:', this.receivedCards);
      this.cardsImagesURL = cards.map(card => card.dateiname);
    });
  }
  
}
