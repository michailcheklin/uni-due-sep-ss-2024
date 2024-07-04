import {Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {NgForOf} from "@angular/common";
import {Duell} from "../classes/duell";
import {DuellService} from "../service/duell.service";
import {ActivatedRoute, ParamMap} from "@angular/router";
import {CookieService} from "ngx-cookie-service";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {DuellComponent} from "../duell/duell.component";

@Component({
  selector: "app-duel-history",
  standalone: true,
  templateUrl: "./duel-history.component.html",
  imports: [
    NgForOf
  ],
  styleUrl: "./duel-history.component.less"
})

export class DuellHistoryComponent implements OnInit{
  @ViewChild('zurueckblaetternButton') zurueckblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('vorblaetternButton') vorblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('angezeigteErgebnisseLabel') angezeigteErgebnisseLabel!: ElementRef<HTMLDivElement>;

  alleDuelle:Duell[] = [];
  currentUserID:number = -1;
  uuid="";
  displayedValues:any[] = []

  constructor(public duellservice:DuellService, private route:ActivatedRoute,
              private cookies:CookieService, private userservice:UserService){

  }

  ngOnInit() {

    this.uuid = this.cookies.get("UUID");
    this.route.paramMap.subscribe((params:ParamMap) => {
      const id = params.get('number');
      if (id !== null) {
        this.currentUserID = +id;
      } else {
        this.currentUserID = +this.uuid;
      }

    });
    this.refreshHistory();


  }

  refreshHistory(){
    this.duellservice.getAllDuels().subscribe((data:Duell[]) =>{
      this.alleDuelle = data;
      this.alleDuelle = this.alleDuelle.filter(d => {return [d.benutzerA, d.benutzerB].includes(this.currentUserID) && !d.running;}
    )

      console.log(this.alleDuelle);
      this.updateDisplayedEntries();
    })
  }

  updateDisplayedEntries(){
    debugger;
    for(const [index, duell] of this.alleDuelle.entries()){
      debugger;
      let displayEntry:any[] = [];
      displayEntry.push(index+1);

      let gegnerID:number = -1;
      this.duellservice.getGegner(duell.duellId??-1, this.currentUserID).subscribe(
        (x:number) => {
          gegnerID=x;
          let gegner:User = new User("-1", "");
          this.userservice.getUserData(gegnerID.toString()).subscribe(
            (data:User) => {
              gegner=data;
              displayEntry.push(gegner.benutzername)

            }
          )
        }
      )




      let teilnehmer:number[] = [-1, -1];
      this.duellservice.getParticipants(duell.duellId??-1).subscribe(
        (data:number[]) => {
          teilnehmer = data;
          if(this.currentUserID === teilnehmer[0]){
            displayEntry.push(duell.duellstatistikBenutzerA[DuellComponent.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG]);
            displayEntry.push(this.verbalizeWinningStatus(duell.duellstatistikBenutzerA[DuellComponent.SCHLUESSEL_GEWINNSTATUS]))
          } else if(this.currentUserID === teilnehmer[1]){
            displayEntry.push(duell.duellstatistikBenutzerB[DuellComponent.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG]);
            displayEntry.push(this.verbalizeWinningStatus(duell.duellstatistikBenutzerB[DuellComponent.SCHLUESSEL_GEWINNSTATUS]))
          }
        }
      )


      console.log(displayEntry);
      this.displayedValues.push(displayEntry);
    }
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
