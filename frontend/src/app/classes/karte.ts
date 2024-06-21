export class Karte {
  karteID: number;
  kartenname: string;
  seltenheit: string;
  angriffspunkte: number;
  verteidigungspunkte: number;
  beschreibung: string;
  dateiname: string;

  constructor(kartenID: number, kartenname: string, seltenheit: string, angriffspunkte: number, verteidigungspunkte: number, beschreibung: string, pfadZumKartenbild: string) {
    this.karteID = kartenID;
    this.kartenname = kartenname;
    this.seltenheit = seltenheit;
    this.angriffspunkte = angriffspunkte;
    this.verteidigungspunkte = verteidigungspunkte;
    this.beschreibung = beschreibung;
    this.dateiname = pfadZumKartenbild;
  }

  static calculateRarity(seltenheit: string) {
    if (seltenheit.toLowerCase() === "normal") {
      return 1;
    } else if (seltenheit.toLowerCase() === "selten") {
      return 2;
    } else if (seltenheit.toLowerCase() == "legendaer") {
      return 3;
    } else {
      return 0;
    }
  }
}
