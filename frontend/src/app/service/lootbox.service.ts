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

}