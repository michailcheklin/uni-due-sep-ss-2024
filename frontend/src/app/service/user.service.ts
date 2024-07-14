import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable, retry} from "rxjs";
import {User} from "../classes/user";
import {UserOnlineStatusMessage, UserOnlineStatusMessageType} from "../classes/user-online-status-message";
import {webSocket} from 'rxjs/webSocket';
import {CookieService} from "ngx-cookie-service";


@Injectable({
  providedIn: 'root'
})
export class UserService {
  private backend_url: string = "http://localhost:8080/benutzer";
  private reconDelay = 5000;
  private reconAttempts = 10;

  private webSocketSubject;
  private connection$: Observable<any>;

  private uuid:string

  constructor(private httpClient: HttpClient, private cookies:CookieService) {
    this.webSocketSubject = webSocket("ws://localhost:8080/socket");
    this.connection$ = this.createConnection();
    this.uuid = this.cookies.get("UUID");
  }

  public getUserData(id: string): Observable<User> {
    if (id == "666") {
      return new Observable<User>(subscriber => subscriber.next(new User("666", "Franz")))
    } else if(id=="-420") {
      return new Observable<User>(subscriber => subscriber.next(new User("-420", "[COMPUTER]")))
    }
    return this.httpClient.get<User>(this.backend_url + "/suchen/" + id);
  }

  public sendProfilePicture(file: File) {
    //let formData = new FormData();
    //formData.append("file", file);
    return this.httpClient.post(this.backend_url, file)
  }

  public changeProfilePicture(path: string, id: string) {
    return this.httpClient.post(this.backend_url + "/profilbild/" + id + "?profilBildPfad=" + path, {}, {responseType: "text"});
  }


  public getAlleBenutzer() : Observable<User[]> {
    return this.httpClient.get<User[]>(`${this.backend_url}/alle`);
  }

  public setOnlineStatus(id:number, onlineStatus:UserOnlineStatusMessageType) {
    console.log(`Online status message ${onlineStatus} sent to uid ${id}`)

    /*
    * Fallback auf aktuelle UserID laut Cookies, wenn UserID nicht bekannt
    * (in app.component.ts gibt this.cookies.get("UUID") den leeren String aus)
    * */
    if(id<0){
      id = (this.uuid as unknown as number);
    }

    let statusToPost:string = "";


    switch(onlineStatus){
      case UserOnlineStatusMessageType.EINGELOGGT:
        statusToPost="Online";
        break;
      case UserOnlineStatusMessageType.AUSGELOGGT:
        statusToPost="Offline";
        break;
      case UserOnlineStatusMessageType.DUELL_BEIGETRETEN:
        statusToPost="Im Duell";
        break;
      case UserOnlineStatusMessageType.DUELL_VERLASSEN:
        statusToPost="Online";
        break;
      case UserOnlineStatusMessageType.CONNECTED:
        statusToPost="Online";
        break;
    }


    return this.httpClient
      .post(this.backend_url + "/setze-benutzeronlinestatus/" + id  + "?neuerStatus="  + statusToPost  , {"id":id, "onlineStatus":statusToPost});

  }



  /*
  * Websocket
  * */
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

  public sendMessage(msg: UserOnlineStatusMessage) {
    this.webSocketSubject.next(msg);
  }



}
