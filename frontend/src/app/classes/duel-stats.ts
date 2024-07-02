export class DuelStats {


    duellstatistikID:number = -1;


    duellID:number = -1;


  /*
  * Gewinnstatusse
  * */

   spielerAGewonnen:boolean = false;


   spielerBGewonnen:boolean = false;


  /*
  * Erhaltene SEP-Coins
  * */

    spielerASEPCoinsErhalten:number = 0;


    spielerBSEPCoinsErhalten:number = 0;


  /*
  * Erhaltene Leaderboardpunkte
  * */

    spielerALeaderboardpunkteErhalten:number = 0;


    spielerBLeaderboardpunkteErhalten:number = 0;


  /*
  * Verursachter Schaden
  * */

    spielerASchadenVerursacht:number = 0;


    spielerBSchadenVerursacht:number = 0;


  /*
  * Spieler A Karten gespielt
  * */

    spielerANormaleKartenGespielt:number = 0;

    spielerASelteneKartenGespielt:number = 0;

    spielerALegendaereKartenGespielt:number = 0;


  /*
   * Spieler B Karten gespielt
   * */

    spielerBNormaleKartenGespielt:number = 0;

    spielerBSelteneKartenGespielt:number = 0;

    spielerBLegendaereKartenGespielt:number = 0;


  /*
   * Spieler A Karten geopfert
   * */

    spielerANormaleKartenGeopfert:number = 0;

    spielerASelteneKartenGeopfert:number = 0;

    spielerALegendaereKartenGeopfert:number = 0;

  /*
   * Spieler B Karten geopfert
   * */

    spielerBNormaleKartenGeopfert:number = 0;

    spielerBSelteneKartenGeopfert:number = 0;

    spielerBLegendaereKartenGeopfert:number = 0;
}
