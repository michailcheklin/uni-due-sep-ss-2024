import {Component, ElementRef, ViewChild} from '@angular/core';
import {NgForOf} from "@angular/common";

@Component({
  selector: "app-duel-history",
  standalone: true,
  templateUrl: "./duel-history.component.html",
  imports: [
    NgForOf
  ],
  styleUrl: "./duel-history.component.less"
})

export class DuellHistoryComponent{
  @ViewChild('zurueckblaetternButton') zurueckblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('vorblaetternButton') vorblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('angezeigtePlaetzeLabel') angezeigtePlaetzeLabel!: ElementRef<HTMLDivElement>;

  constructor(){

  }



}
