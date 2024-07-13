import {AfterViewInit, Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {NgForOf} from "@angular/common";
import {Duell} from "../classes/duell";
import {DuellService} from "../service/duell.service";
import {ActivatedRoute, ParamMap} from "@angular/router";
import {CookieService} from "ngx-cookie-service";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {DuellComponent} from "../duell/duell.component";

const eintraegeProSeite:number = 10;

@Component({
  selector: "app-duel-history",
  standalone: true,
  templateUrl: "./duel-history.component.html",
  imports: [
    NgForOf
  ],
  styleUrl: "./duel-history.component.less"
})

export class DuellHistoryComponent implements OnInit, AfterViewInit{


  @ViewChild('zurueckblaetternButton') zurueckblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('vorblaetternButton') vorblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('angezeigteErgebnisseLabel') angezeigteErgebnisseLabel!: ElementRef<HTMLDivElement>;

  alleDuelle:Duell[] = [];
  currentUserID:number = -1;
  uuid="";
  displayedValues:any[] = new Array(eintraegeProSeite).fill(new Array(4).fill(""))
  page: number = 1;
  lastpage: number = 1;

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
    this.page = 1;
    this.refreshHistory();


  }

  ngAfterViewInit(): void {
    this.updateButtonStates();
  }



  refreshHistory(){
    this.duellservice.getAllDuels().subscribe((data:Duell[]) =>{
      this.alleDuelle = data;
      this.alleDuelle = this.alleDuelle.filter(d => {return [d.benutzerA, d.benutzerB].includes(this.currentUserID) && !d.running;})
      this.alleDuelle = this.alleDuelle.reverse();
      this.lastpage = Math.max(1, Math.ceil(this.alleDuelle.length / eintraegeProSeite));
      console.log(this.alleDuelle);
      this.updateDisplayedEntries();
      debugger;
      this.updateButtonStates();
      debugger;
    })
  }

  updateDisplayedEntries(){
    debugger;
    for(let i = 0; i < this.displayedValues.length; i++){
      debugger;
      const index = (eintraegeProSeite) * (this.page - 1) + i;
      const duell:Duell = this.alleDuelle[index];

      console.log(duell)
      let displayEntry:any[] = [];
      displayEntry.push(index+1);

      if(duell) {
        let gegnerID: number = -1;
        this.duellservice.getGegner(duell.duellId ?? -1, this.currentUserID).subscribe(
          (x: number) => {
            gegnerID = x;
            if(x != -420){
              let gegner: User = new User("-1", "");
              this.userservice.getUserData(gegnerID.toString()).subscribe(
                (data: User) => {
                  gegner = data;
                  displayEntry.push(gegner.benutzername)

                }
              );
            } else {
              displayEntry.push("[COMPUTER]")
            }
          }
        )


        let teilnehmer: number[] = [-1, -1];
        this.duellservice.getParticipants(duell.duellId ?? -1).subscribe(
          (data: number[]) => {
            teilnehmer = data;
            if (this.currentUserID === teilnehmer[0]) {
              displayEntry.push(duell.duellstatistikBenutzerA[DuellComponent.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG]);
              displayEntry.push(this.verbalizeWinningStatus(duell.duellstatistikBenutzerA[DuellComponent.SCHLUESSEL_GEWINNSTATUS]))
            } else if (this.currentUserID === teilnehmer[1]) {
              displayEntry.push(duell.duellstatistikBenutzerB[DuellComponent.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG]);
              displayEntry.push(this.verbalizeWinningStatus(duell.duellstatistikBenutzerB[DuellComponent.SCHLUESSEL_GEWINNSTATUS]))
            }
          }
        )


        console.log(displayEntry);
        this.displayedValues[i] = displayEntry;
      } else {
        this.displayedValues[i] = new Array(4).fill("")
      }
    }

    if (this.angezeigteErgebnisseLabel) {
      this.angezeigteErgebnisseLabel.nativeElement.innerText =
        `Ergebnisse ${(this.alleDuelle.length===0) ? 0 : (eintraegeProSeite * (this.page - 1) + 1)}-${Math.min(this.page * eintraegeProSeite, this.alleDuelle.length)} von ${this.alleDuelle.length}`;
    }
  }

  umblaettern(richtung: "zurück" | "vor"): void {
    if (richtung === "vor" && this.page < this.lastpage) {
      this.page++;
    } else if (richtung === "zurück" && this.page > 1) {
      this.page--;
    }
    console.log(`Page - ${this.page}/${this.lastpage}`)
    this.refreshHistory();
  }

  private updateButtonStates(): void {
    if (this.zurueckblaetternButton) {
      debugger;
      this.zurueckblaetternButton.nativeElement.disabled = this.page === 1;
      debugger;
    }

    if (this.vorblaetternButton) {
      debugger;
      this.vorblaetternButton.nativeElement.disabled = this.page === this.lastpage;
      debugger;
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
