import {Injectable} from '@angular/core';
import {webSocket} from 'rxjs/webSocket';
import {Observable, retry} from "rxjs";
import {DuellMessage} from "../classes/duell-message";
import {HttpClient} from "@angular/common/http";
import {Duell} from "../classes/duell";

@Injectable({
  providedIn: 'root'
})
export class DuellService {


  private backend_url: string = "localhost:8080/duell/";
  private reconDelay = 5000;
  private reconAttempts = 10;

  private webSocketSubject;
  private connection$: Observable<any>;

  constructor(private httpClient: HttpClient) {
    this.webSocketSubject = webSocket("ws://" + this.backend_url + "socket");
    this.connection$ = this.createConnection();
  }

  createConnection(): Observable<any> {
    return new Observable(observer => {
      this.webSocketSubject.pipe(
        retry({count: this.reconAttempts, delay: this.reconDelay})
      ).subscribe({
        next: (message) => observer.next(message),
        error: (error) => observer.error(error),
        complete: () => observer.complete()
      });
    })
  }

  public connect(): Observable<any> {
    if (!this.connection$) {
      this.connection$ = this.createConnection()
    }
    return this.connection$
  }

  public disconnect(): void {

  }

  public sendMessage(msg: DuellMessage) {
    this.webSocketSubject.next(msg);
  }

  public initializeDuell(userAId: string, userBId: string) {
    return this.httpClient.post(`http://${this.backend_url}start?userAId=${userAId}&userBId=${userBId}`, {}, {responseType: "text"});
  }

  public sendDuellRequest(userAId: string, userBId: string) {
    //TODO
    return this.httpClient.post("http://" + this.backend_url + "sendDuellRequest?userAId=" + userAId + "&userBId=" + userBId, {}, {responseType: "text"})
  }

  public sendSelectedDeck(userID: string, deckID: number) {
    return this.httpClient.post("http://" + this.backend_url + "selectDeck/" + userID, deckID, {responseType: "text"});
  }

  public getRunningDuell(userID: string) {
    return this.httpClient.get("http://" + this.backend_url + "running/" + userID, {responseType: "text"});
  }


  public getTurn(userID: string) {
    return this.httpClient.get<string>("http://" + this.backend_url + "turn/" + userID);
  }

  public getDuell(userId: string) {
    return this.httpClient.get<Duell>("http://" + this.backend_url + "get/" + userId)
  }
  public getDuellById(duellID: number) {
    return this.httpClient.get<Duell>("http://" + this.backend_url + "getByDuellId/" + duellID)
  }

  public getParticipants(duellID: number): Observable<number[]> {
    return this.httpClient.get<number[]>("http://" + this.backend_url + "teilnehmer" +
    "?duellID=" + duellID);
  }

  public getAllDuels():Observable<Duell[]>{
    return this.httpClient.get<Duell[]>("http://" + this.backend_url + "alle-duelle")
  }

  public getGegner(duellID:number, benutzerID:number){
    return this.httpClient.get<number>("http://" + this.backend_url + "get-gegner"
    + "?duellID=" + duellID + "&benutzerID=" + benutzerID);
  }

  public startComputerDuell(benutzerID: number) {
    return this.httpClient.post("http://" + this.backend_url + "computerDuell", benutzerID);
  }
}
