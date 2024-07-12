import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CookieService } from 'ngx-cookie-service';
import { CommonModule } from '@angular/common';
import { ProfileComponent } from '../profile/profile.component';
import { switchMap } from 'rxjs';

// curl comands:
// simulate a game being played (the game is not counted as played for the rest of the components)
// curl -X POST "http://localhost:8080/backend/tournaments/whoWon" -d "winnerid=3&loserid=7"

// Simulate a userid accepting a tournament invite
// curl -X POST   -H "Content-Type: application/json"   -d '{"userId":"7", "clanId":1}'   http://localhost:8080/backend/tournaments/accept

@Component({
  selector: 'app-tournier',
  templateUrl: './tournier.component.html',
  standalone: true,
  imports: [CommonModule],
  styleUrls: ['./tournier.component.css'],
  providers: [ProfileComponent]
})
export class TournierComponent implements OnInit {
  showActions = false;
  message: string = '';
  showBetting = false;
  showTurnier = false;
  userId: string = '';
  clanId: number = 0;
  clanName: string = '';
  participants: any[] = [];
  playersLeft: any[] = [];
  pendingRequests: any[] = [];
  bets: any = {};
  matches: any[] = [];
  opponentId: number | null = null;
  eliminated = false;

  constructor(
    private http: HttpClient,
    private cookies: CookieService,
    private profileComponent: ProfileComponent
    ) {}

  ngOnInit() {
    this.userId = this.cookies.get('UUID'); 
    console.log('User ID is: ', this.userId);
    
    this.http.get(`http://localhost:8080/benutzer/suchen/${this.userId}`)
      .pipe(
        switchMap((response: any) => {
          this.clanName = response.clan;
          console.log('Clan name is: ', this.clanName);
          if (this.clanName == null){
            this.message = 'Trete zuerst einem Clan bei!';
          }
          return this.http.get(`http://localhost:8080/clan/clanByName`, { params: { clanName: this.clanName } });
        })
      )
      .subscribe((response: any) => {
        this.clanId = response.clandID;
        console.log('Clan ID is: ', this.clanId);
        this.checkTournamentStatus();
      }, (error) => {
        console.error('Error:', error);
      });
    }

  suggestTournament() {
    const tournamentRequest = {
      clanId: this.clanId
    };

    this.http.post('http://localhost:8080/backend/tournaments', tournamentRequest)
      .subscribe(response => {
        console.log('Tournament created:', response);
        window.location.reload();
      });
  }

  acceptTournament() {
    const request = {
      userId: this.userId,
      clanId: this.clanId
    };

    this.http.post('http://localhost:8080/backend/tournaments/accept', request)
      .subscribe(response => {
        console.log('Tournament accepted:', response);
        this.checkTournamentStatus();
        window.location.reload();
      });
  }

  declineTournament() {
    const request = {
      userId: this.userId,
      clanId: this.clanId
    };

    this.http.post('http://localhost:8080/backend/tournaments/decline', request)
      .subscribe(response => {
        console.log('Tournament declined:', response);
        window.location.reload();
      });
  }

  placeBet(betOnUsername: string | null) {
    const request = {
      userId: this.userId,
      clanId: this.clanId,
      betOnUsername: betOnUsername
    };
    console.log('Betting now on: ', betOnUsername);
    if (betOnUsername == null)
      {
        betOnUsername = "-1";
      }
    console.log('Betting changed to: ', betOnUsername);


    this.http.post('http://localhost:8080/backend/tournaments/bet', request)
      .subscribe(response => {
        console.log('Bet placed:', betOnUsername);
        window.location.reload();
      });
  }

  checkTournamentStatus() {
      this.http.get<any>(`http://localhost:8080/backend/tournaments/status?userId=${this.userId}&clanId=${this.clanId}`)
      .subscribe(response => {
        const active = response.active;
        const started = response.started;
        const pendingRequests = response.pendingRequests;
        this.participants = response.players;
        this.playersLeft = response.participants;
        this.pendingRequests = pendingRequests;
        this.matches = response.matches;

        if (active) {
          if (started) {
            if (pendingRequests.includes(Number(this.userId))) {
              this.showBetting = true;
              this.message = "Wer wird das Turnier gewinnen?."
            } else {
              this.showTurnier = true;
              this.determineOpponent();
              if (!this.playersLeft.includes(Number(this.userId))) {
                this.eliminated = true;
                this.message = "Du wurdest eliminiert.";
              } else {
                switch (response.roundsLeft) {
                  case 1:
                      this.message = "Finale";
                      break;
                  case 2:
                      this.message = "Halbfinale";
                      break;
                      case 3:
                      this.message = "Viertelfinale";
                      break;
                      default:
                    this.message = "Mehr als 3 Runden übrig";
              }
              }
            }
          } else if (pendingRequests.includes(Number(this.userId))) {
            this.showActions = true;
          } else {
            this.message = 'Warten auf andere Mitglieder, um die Einladung anzunehmen';
          }
        } else {
          this.message = '';
        }
      });
  }


  determineOpponent() {
    this.matches.forEach(match => {
      if (match.includes(Number(this.userId))) {
        this.opponentId = match.find((id: number) => id.toString() !== this.userId) || null;
      }
    });

    if (!this.opponentId) {
      this.message = "Warten auf andere Spieler, um die aktuelle Runde zu beenden.";
    }
  }

  startDuel(opponentId: number | null) {
    console.log(`Duell startet`);
    if (opponentId !== null) {
      return this.http.post(
        `http://localhost:8080/duell/sendDuellRequest?userAId=${this.userId}&userBId=${opponentId}`,
        {},
        { responseType: "text" }
      ).subscribe(
        (response) => {
          console.log('Duel request sent successfully:', response);
        },
        (error) => {
          console.error('Error sending duel request:', error);
        }
      );
      } else {
      console.log(`Opponent ID is null`);
      return "Opponent ID is null"
    }

  }
}
