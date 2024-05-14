export class Karte {
  karteID: number;
  kartenname: string;
  seltenheit: string;
  angriffspunkte: number;
  verteidigungspunkte: number;
  beschreibung: string;
  pfadZumKartenbild: string;

  constructor(kartenID: number, kartenname: string, seltenheit: string, angriffspunkte: number, verteidigungspunkte: number, beschreibung: string, pfadZumKartenbild: string) {
    this.karteID = kartenID;
    this.kartenname = kartenname;
    this.seltenheit = seltenheit;
    this.angriffspunkte = angriffspunkte;
    this.verteidigungspunkte = verteidigungspunkte;
    this.beschreibung = beschreibung;
    this.pfadZumKartenbild = pfadZumKartenbild;
  }
}
