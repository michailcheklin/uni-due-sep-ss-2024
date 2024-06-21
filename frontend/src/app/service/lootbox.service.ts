import { Injectable } from '@angular/core';
import { User } from '../classes/user';

@Injectable({
  providedIn: 'root'
})
export class LootboxService {
  private boxPrices = {
    bronze: 100,
    silver: 250,
    gold: 500
  };
  /*

  constructor() { }wd
  

  buyBox(user: User, rarity: string): boolean {
    const price = this.boxPrices[rarity];
    if (user.coins >= price) {
      user.coins -= price;
      return true;
    }
    return false;
  }

  getBoxPrice(rarity: string): number {
    return this.boxPrices[rarity];
  }
  */
}