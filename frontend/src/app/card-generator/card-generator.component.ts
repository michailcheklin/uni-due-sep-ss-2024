import {Component, Input, numberAttribute} from '@angular/core';
import {NgOptimizedImage, NgStyle} from "@angular/common";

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
  @Input() image: string = "../../assets/Witch.jpg";
  @Input() seltenheit: string = "Legendär";
  rarity: number = 3;
  @Input({transform: numberAttribute}) attack: number = 200;
  @Input({transform: numberAttribute}) defense: number = 100;
  @Input() title: string = "Magierin";
  @Input() description: string = "Hier steht die Beschreibung der Karte drin. Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At vero eos.";

  ngOnInit(): void {
    if (this.seltenheit == "Normal") {
      this.rarity = 1;
    } else if (this.seltenheit == "Selten") {
      this.rarity = 2;
    } else {
      this.rarity = 3;
    }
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
