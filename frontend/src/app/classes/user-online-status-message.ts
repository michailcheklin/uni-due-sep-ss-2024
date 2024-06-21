export class UserOnlineStatusMessage{
  public type:UserOnlineStatusMessageType;
  public content: string;
  constructor(type: UserOnlineStatusMessageType, content: string|object) {
    this.type = type;
    this.content = (typeof content === "object") ? JSON.stringify(content) : content;
  }




}

export enum UserOnlineStatusMessageType{
  EINGELOGGT="EINGELOGGT",
  AUSGELOGGT="AUSGELOGGT",
  DUELL_BEIGETRETEN="DUELL_BEIGETRETEN",
  DUELL_VERLASSEN="DUELL_VERLASSEN",
  CONNECTED="CONNECTED"


}
