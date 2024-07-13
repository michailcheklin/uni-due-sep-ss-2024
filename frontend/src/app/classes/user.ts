export class User {

  public static readonly COMPUTER = new User("-420", "[COMPUTER]")

  id: string;
  benutzername: string;
  vorname: string;
  nachname: string;
  email: string;
  geburtsdatum: Date;
  passwort: string;
  leaderboardPunkte: number;
  sepCoins: number;
  isAdmin: boolean;
  profilBildPfad: string;
  onlineStatus: string | undefined;
  leaderboardplatz: number | undefined;
  clan: string;

  constructor(id: string, nickname: string) {
    this.id = id;
    this.benutzername = nickname;
    this.vorname = ""
    this.nachname = ""
    this.email = ""
    this.geburtsdatum = new Date()
    this.passwort = ""
    this.leaderboardPunkte = 0
    this.sepCoins = 0
    this.isAdmin = false
    this.profilBildPfad = ""
    this.clan = ""
    }

  isOnline(id: string | undefined): string {
    //TODO
    if (id) {
      return "online"
    }
    return "offline"

  }
}
