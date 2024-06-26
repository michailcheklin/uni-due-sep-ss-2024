import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {DuelStats} from "../classes/duel-stats";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class DuelStatsService {
  backend_url = "http://localhost:8080";

  constructor(private httpClient: HttpClient) {
  }

  public getDuellStats (duellID:number, benutzer:"A"|"B"):Observable<number[]> {

    return this.httpClient.get<number[]>(this.backend_url + "/duell/get-statistik" + "?duellID=" + duellID
    + "&benutzerbuchstabe=" + benutzer)


  }

  public updateDuelStats(duellID:number, benutzer:"A"|"B", schluessel:number, erhoehung:number){
    return this.httpClient.post(this.backend_url + "/duell/update-statistik",
      {
        "duellID": duellID,
        "benutzer": benutzer,
        "schluessel": schluessel,
        "erhoehung": erhoehung
      })
  }




}
