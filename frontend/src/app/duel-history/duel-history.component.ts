import {Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {NgForOf} from "@angular/common";
import {Duell} from "../classes/duell";
import {DuellService} from "../service/duell.service";
import {ActivatedRoute, ParamMap} from "@angular/router";
import {CookieService} from "ngx-cookie-service";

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
  @ViewChild('angezeigtePlaetzeLabel') angezeigtePlaetzeLabel!: ElementRef<HTMLDivElement>;

  alleDuelle:Duell[] = [];
  currentUserID:number = -1;
  uuid=""

  constructor(private duellservice:DuellService, private route:ActivatedRoute,
              private cookies:CookieService){
    this.uuid = this.cookies.get("UUID");
    this.route.paramMap.subscribe((params:ParamMap) => {
      const id = params.get('id');
      if (id !== null) {
        this.currentUserID = +id;
      } else {
        this.currentUserID = +this.uuid;
      }

    });
  }

  ngOnInit() {

    this.refreshHistory();
    this.filterEntries();

  }

  refreshHistory(){
    this.duellservice.getAllDuels().subscribe((data:Duell[]) =>{
      this.alleDuelle = data;
      console.log(this.alleDuelle);
    })
  }

  filterEntries() {
    this.alleDuelle.filter(d => [d.benutzerA, d.benutzerB].includes(this.currentUserID) && !d.running)
  }


}
