import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, retry } from 'rxjs';
import { WebSocketSubject, webSocket } from 'rxjs/webSocket';

@Injectable({
  providedIn: 'root'
})
export class LivestreamService {

  private backend_url: string = "localhost:8080/livestream/";
  private reconDelay = 5000;
  private reconAttempts = 10;
  private duellId = -1;

  private webSocketSubject: WebSocketSubject<any> | undefined;
  private connection$: Observable<any> | undefined;

  constructor(private httpClient: HttpClient) {
  }

  createConnection(duellId: number): Observable<any> {
    console.log("Connection to Duell " + duellId + " established")
    this.webSocketSubject = webSocket("ws://" + this.backend_url + duellId);
    return new Observable(observer => {
      this.webSocketSubject?.pipe(
        retry({ count: this.reconAttempts, delay: this.reconDelay })
      ).subscribe({
        next: (message) => observer.next(message),
        error: (error) => observer.error(error),
        complete: () => observer.complete()
      });
    })
  }

  getAllStreams() {
    return this.httpClient.get<number[]>("http://" + this.backend_url + "get/all");
  }

  public connect(duellId: number): Observable<any> {
    if (!this.connection$) {
      this.connection$ = this.createConnection(duellId)
    }
    return this.connection$
  }

  public disconnect(): void {
    this.webSocketSubject?.unsubscribe();
  }

  public sendMessage(msg: String) {
    this.webSocketSubject?.next(msg);
  }

  startStream(duellID: number) {
    return this.httpClient.post("http://" + this.backend_url + "createStream", duellID,{responseType: "text"})
  }
}
