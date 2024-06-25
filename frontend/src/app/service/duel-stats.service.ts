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

  public getDuellStats (duellID:number):Observable<DuelStats> {
    return this.httpClient.get<DuelStats>(this.backend_url + "/duellstatistik/get/" + duellID);
  }


}
