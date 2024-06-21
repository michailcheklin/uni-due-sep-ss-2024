import {Component, Input, numberAttribute} from '@angular/core';
import {NgOptimizedImage, NgStyle} from "@angular/common";
import {Karte} from "../classes/karte";

@Component({
  selector: 'app-card-generator',
  standalone: true,
  imports: [
    NgOptimizedImage,
    NgStyle
  ],
  templateUrl: './card-generator.component.html',
  styleUrl: './card-generator.component.less'
})
export class CardGeneratorComponent {
  @Input() image: string = "";
  @Input() seltenheit: string = "";
  rarity: number = 0;
  @Input({transform: numberAttribute}) attack: number = 0;
  @Input({transform: numberAttribute}) defense: number = 0;
  @Input() title: string = "";
  @Input() description: string = "";

  ngOnInit(): void {
    this.rarity = Karte.calculateRarity(this.seltenheit);
  }

  getCardImage() {
    return "../../assets/" + this.image;
  }

  getBackgroundImage(): string {
    switch (this.rarity) {
      case 1:
        return "../../assets/Kupfer.jpg";
      case 2:
        return "../../assets/Silber.jpg";
      case 3:
        return "../../assets/Gold.jpg";
      default:
        return "../../assets/Silver.jpg";
    }
  }

}
