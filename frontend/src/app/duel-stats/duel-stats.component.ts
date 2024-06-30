/*
* Info:
* Um für den Meilenstein "Prototyp fertig" meine zugewiesenen Artefakte
* vorzeigen zu können, habe ich bereits in einem Branch unter dem Duell-Branch
* einen Entwurf erstellt, wie die Duellstatistiken aussehen können, aber, da die
* Duellstatistiken direkt vom Duell abhängen, und das Duell aktuell (Stand 9. Juni 2024, 13:00 Uhr)
* außer dem Testbutton noch nicht vorliegt, konnte ich meine Klassen nicht an das Duell abstimmen.
* */


import {Component, OnInit} from '@angular/core';
import {CookieService} from "ngx-cookie-service";
import {DuelStats} from "../classes/duel-stats";
import {DuelStatsService} from "../service/duel-stats.service";
import {ActivatedRoute, Router} from "@angular/router";
import {DuellService} from "../service/duell.service";
import {UserService} from "../service/user.service";

@Component({
  templateUrl: "./duel-stats.component.html",
  styleUrls: ['./duel-stats.component.less'],
  standalone: true,
  selector: 'app-deckstats',
})

export class DuelStatsComponent implements OnInit{


  duelstatsBenutzerA:number[] = new Array(10).fill(0);
  duelstatsBenutzerB:number[] = new Array(10).fill(0);
  uuid: string = "";
  selectedID:number = -1;
  participants:number[] = [];
  benutzernameA:string = "";
  benutzernameB:string = "";

  constructor(
    private duelstatsservice:DuelStatsService, private cookies: CookieService,  private route: ActivatedRoute ,
    private router:Router, private duellService:DuellService, private userService:UserService
  ) {
  }

  navigateToProfile() {
    this.router.navigate(['/profile']);
  }

  ngOnInit(): void {

    /*
    * Welche Duel-Statistiken abgerufen werden, hängt von der Zahl ab, die nach "localhost:4200/duel-stats/" kommt
    * */
    this.uuid = this.cookies.get("UUID");
    this.route.paramMap.subscribe(params => {
      const id = params.get('number');
      if (id !== null) {
        this.selectedID = +id;
      }

    });

    this.duellService.getParticipants(this.selectedID).subscribe(
      (data:number[]) => {
        this.participants = data;
      }
    );

    this.refreshStats();

  }

  refreshStats():void{
    this.duelstatsservice.getDuellStats(this.selectedID, "A")
      .subscribe((duelstats: number[]) => this.duelstatsBenutzerA = duelstats);

    this.userService.getAlleBenutzer().subscribe(data => {
      this.benutzernameA =  data.filter(x => +x.id == this.participants[0])[0].benutzername
    })

    this.duelstatsservice.getDuellStats(this.selectedID, "B")
      .subscribe((duelstats: number[]) => this.duelstatsBenutzerB = duelstats);

    this.userService.getAlleBenutzer().subscribe(data => {
      this.benutzernameB =  data.filter(x => +x.id == this.participants[1])[0].benutzername
    })

  }

  verbalizeWinningStatus(winningStatus:number):string{
    switch (winningStatus){
      case 0:
        return "Verloren";
      case 1:
        return "Gewonnen";
      case -1:
        return "Aufgegeben";
      default:
        return "???";
    }
  }

}
