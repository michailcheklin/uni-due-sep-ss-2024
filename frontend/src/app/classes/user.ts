export class User {
  id: string | undefined;
  benutzername: string | undefined;
  vorname: string | undefined;
  nachname: string | undefined;
  email: string | undefined;
  geburtsdatum: Date | undefined;
  passwort: string | undefined;
  leaderboardPunkte: number | undefined
  sepCoins: number | undefined
  isAdmin: boolean | undefined;
  profilBildPfad: string | undefined;

  constructor(id: string | undefined, nickname: string | undefined) {
    this.id = id;
    this.benutzername = nickname;
  }

  isOnline(id: string | undefined): string {
    //TODO
    if (id) {
      return "online"
    }
    return "offline"

  }
}
