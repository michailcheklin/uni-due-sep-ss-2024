import {Injectable} from '@angular/core';
import {webSocket} from 'rxjs/webSocket'

@Injectable({
  providedIn: 'root'
})
export class DuellService {
  private backend_url: string = "ws://localhost:8080/duell/";

  public webSocketSubject = webSocket(this.backend_url + "socket");
  public CardSocket$ = this.webSocketSubject.multiplex(
    () => ({subscribe: "CardPlayed"}),
    () => ({unsubscribe: "CardPlayed"}),
    (msg: any) => msg.type === "CardPlayed"
  )

  //public webSocket: Observable<string> = this.webSocketSubject.asObservable();

  updateInterval(interval: number) {
    this.webSocketSubject.next(JSON.stringify(interval));
  }
}
