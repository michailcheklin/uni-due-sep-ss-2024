import {Karte} from "../classes/karte";

export class ObjUserInternalInfo {
    userId: number;
    bronzeBoxes: number;
    silverBoxes: number;
    goldBoxes: number;
    collectedCards: Karte[];
  
    constructor(userId: number, bronzeBoxes: number, silverBoxes: number, goldBoxes: number, collectedCards: Karte[]) {
      this.userId = userId;
      this.bronzeBoxes = bronzeBoxes;
      this.silverBoxes = silverBoxes;
      this.goldBoxes = goldBoxes;
      this.collectedCards = collectedCards;
    }
  }
  