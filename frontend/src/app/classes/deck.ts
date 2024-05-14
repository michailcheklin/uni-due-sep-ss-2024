import {Karte} from "./karte";

export class Deck {

  id: number | undefined;
  name: String | undefined;
  //cards: [card_id: number, count: number, max_count: number] | undefined;
  //cards: {[card_id: string]: number} | undefined;
  cards: Karte[] | undefined;

  // [["1",5],["3",1],["7",2]]
  // {"1":5,"3":1,...}

  //let dictionary = Object.fromEntries(data.map(entry => [entry[0],entry[1]]))

  //constructor(id:string, name:string){
  //    this.id=id;
  //    this.name=name;
  //}
  // testFunktion(card_id: string){
  //     if (this.cards === undefined) {
  //         return;
  //     }
  //     return this.cards[card_id];
  // }

  //this.testFunktion("5")?? 0;
}
