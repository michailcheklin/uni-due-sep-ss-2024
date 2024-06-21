import {AfterViewInit, Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {NgForOf} from "@angular/common";
import {UserService} from "../service/user.service";
import {User} from "../classes/user";
import {CookieService} from "ngx-cookie-service";
import {UserOnlineStatusMessage, UserOnlineStatusMessageType} from "../classes/user-online-status-message";
import {WebsocketService} from "../service/websocket.service";
import {GSocketMessage, GSocketMessageType} from "../classes/gsocket-message";
import {Router} from "@angular/router";
import {FormsModule} from "@angular/forms";

const eintraegeProSeite: number = 10;


@Component({
  selector: 'app-root',
  standalone: true,
  templateUrl: './leaderboard.component.html',
  imports: [
    NgForOf,
    FormsModule
  ],
  styleUrl: './leaderboard.component.less'
})


export class LeaderboardComponent implements OnInit, AfterViewInit {
  @ViewChild('zurueckblaetternButton') zurueckblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('vorblaetternButton') vorblaetternButton!: ElementRef<HTMLButtonElement>;
  @ViewChild('angezeigtePlaetzeLabel') angezeigtePlaetzeLabel!: ElementRef<HTMLDivElement>;
  @ViewChild('searchbox') searchbox!: ElementRef<HTMLInputElement>

  allUsers: User[] = [];
  displayitems: string[][] = new Array(eintraegeProSeite).fill("");
  uuid: string = "";
  page: number = 1;
  lastpage: number = 1;
  searchbarContent:string = "";

  constructor(private userService: UserService, private cookies: CookieService,
              private gSocketService: WebsocketService, private router:Router) {
    this.gSocketService.connect().subscribe({
      next: data => {

        this.handleGMessage(data)

      },
      error: err => {
      },
    })
  }

  ngOnInit(): void {
    this.uuid = this.cookies.get("UUID");
    /*
    * Am Anfang wird die erste Seite angezeigt, also die ersten 10 Plätze
    * In dieser Seite kann man nicht zurückblättern
    * */
    this.page = 1;
    this.refreshLeaderBoard(this.searchbarContent);

    // this.userService.connect().subscribe(msg => {
    //     this.handleMessage(<UserOnlineStatusMessage>msg);
    //     this.refreshLeaderBoard();
    //   }
    // )
  }

  ngAfterViewInit(): void {
    this.updateButtonStates();
  }


  onSearchInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.refreshLeaderBoard(input.value);

  }
  /*
  * Berechnung der Leaderboarddaten
  * Da permanent auf Änderungen geprüft wird, werden die Daten über Observable erhalten.
  * Basierend auf den aktuellen Daten werden die Leaderboardeinträge und die Status der Buttons aktualisiert
  * */
  refreshLeaderBoard(filter:string): void {
    this.userService.getAlleBenutzer().subscribe((users: User[]) => {
      console.log("Refreshing Leaderboard...")
      this.searchbarContent = filter;
      this.allUsers = users;
      this.allUsers.sort((x: User, y: User) => (y.leaderboardPunkte ?? 0) - (x.leaderboardPunkte ?? 0));
      for(let i:number = 1; i<=this.allUsers.length; i++){
        this.allUsers[i-1].leaderboardplatz = i;
      }
      this.allUsers = this.allUsers.filter(x => x.benutzername?.toLowerCase().match(".*" + filter.toLowerCase() + ".*"));
      this.lastpage = Math.max(1, Math.ceil(this.allUsers.length / eintraegeProSeite));
      this.page = (this.page > this.lastpage) ? this.lastpage : this.page;


      this.updateDisplayedLeaderboardEntries();
      this.updateButtonStates();
    }, error => {
      console.error('Error fetching users', error);
    });
  }

  /*
  * Es werden auf Seite 1 die Plätze 1-10,
  * auf Seite 2 die Plätze 11-20, ... dargestellt.
  * Basierend auf der aktuellen Seite werden die
  * entsprechenden Plätze aus der sortierten Datenbank auf dem Leaderboard angezeigt.
  * Ist die letzte Seite nicht vollständig, ist die Leaderboardzeile leer
  * (z. B. Platz 40 bei 39 registrierten Benutzern)
  * */
  updateDisplayedLeaderboardEntries(): void {
    for (let i = 0; i < this.displayitems.length; i++) {
      const index = (eintraegeProSeite) * (this.page - 1) + i;
      const userToDisplay = this.allUsers[index];
      this.displayitems[i] = userToDisplay ? [`${userToDisplay.leaderboardplatz}`, `${this.onlineStatusToSymbol(userToDisplay.onlineStatus)} ${userToDisplay.benutzername ?? ""}`, `${userToDisplay.leaderboardPunkte ?? ""}`] : ["", "", ""];
    }

    if (this.angezeigtePlaetzeLabel) {
      this.angezeigtePlaetzeLabel.nativeElement.innerText =
        `${this.searchbarContent === "" ? "Plätze" : "Ergebnisse"} ${(this.allUsers.length===0) ? 0 : (eintraegeProSeite * (this.page - 1) + 1)}-${Math.min(this.page * eintraegeProSeite, this.allUsers.length)} von ${this.allUsers.length}`;
    }
  }

  /*
  * Wird aufgerufen, sobald man die Buttons zum Blättern klickt.
  * Die Richtung wird bestimmt durch das Argument, welches der Button im HTML sendet.
  * Nachdem die Seite gewechselt wurde, werden die Einträge neu berechnet.
  * Da es sein kann, dass zwischendurch Benutzer ein Duell gewonnen/verloren haben
  * oder neue Benutzer sich registrierten,
  * wird bei jedem Seitenwechsel eine erneute Datenbankabfrage getätigt
  * */
  umblaettern(richtung: "zurück" | "vor"): void {
    if (richtung === "vor" && this.page < this.lastpage) {
      this.page++;
    } else if (richtung === "zurück" && this.page > 1) {
      this.page--;
    }
    console.log(`Page - ${this.page}/${this.lastpage}`)
    this.refreshLeaderBoard(this.searchbarContent);
  }

  /*
  * Hier werden die Status der Buttons zum Blättern bestimmt
  * Der Vorblättern-Button wird gesperrt, wenn man auf der letzten Seite ist
  * Der Zurückblättern-Button wird gesperrt, wenn man auf der ersten Seite ist
  * Sind 10 oder weniger Benutzer registriert, kann man nicht blättern
  * */
  private updateButtonStates(): void {
    if (this.zurueckblaetternButton) {
      this.zurueckblaetternButton.nativeElement.disabled = this.page === 1;
    }

    if (this.vorblaetternButton) {
      this.vorblaetternButton.nativeElement.disabled = this.page === this.lastpage;
    }
  }

  private onlineStatusToSymbol(onlineStatus: string | undefined): string {
    switch (onlineStatus?.toLowerCase()) {
      case "online" :
        return "🟢";
      case "offline":
        return "⚫";
      case "im_duell":
      case "im duell":
        return "⚔";
      default:
        return "❓";
    }
  }


  /*
  * Echtzeit-Funktionen
  * */

  public handleMessage(msg: UserOnlineStatusMessage) {
    console.log("Leaderboard Component - Handled some message and refreshing leaderboard...\nMessage: " + msg);
    this.sendMessage(msg.type, this.uuid);
    this.refreshLeaderBoard(this.searchbarContent);
  }

  public handleGMessage(msg: GSocketMessage) {
    switch (msg.type) {
      case GSocketMessageType.USER_ONLINE:
        let online_user: User | undefined = this.allUsers.find(user => user.id == msg.content)
        if (online_user === undefined) {
          break;
        }
        online_user.onlineStatus = "online";


        break;

      case GSocketMessageType.USER_OFFLINE:
        let offline_user: User | undefined = this.allUsers.find(user => user.id == msg.content)
        if (offline_user === undefined) {
          break;
        }
        offline_user.onlineStatus = "online";
        break;
    }

  }

  sendMessage(type: UserOnlineStatusMessageType, msg: string | object) {
    const userOnlineStatusMessage = new UserOnlineStatusMessage(type, msg)
    console.log("Sending Message: ", userOnlineStatusMessage)
    this.userService.sendMessage(userOnlineStatusMessage)
  }

}

