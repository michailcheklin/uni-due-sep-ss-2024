import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, retry } from 'rxjs';
import { webSocket } from 'rxjs/webSocket';
import { GSocketMessage } from '../classes/gsocket-message';
@Injectable({
  providedIn: 'root'
})
export class WebsocketService {

  private backend_url: string = "localhost:8080/";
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

  public sendMessage(msg: GSocketMessage) {
    this.webSocketSubject.next(msg);
  }
}
