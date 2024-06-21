export class GSocketMessage {

    public type: GSocketMessageType;
    public content: string;

  constructor(type: GSocketMessageType, content: string | object) {
    this.type = type;
    if (typeof content === "object") {

      this.content = JSON.stringify(content)
    } else {
      this.content = content;
    }
  }
}

export enum GSocketMessageType {
  DUELL_REQUEST = "DUELL_REQUEST",
  DUELL_ACCEPT = "DUELL_ACCEPT",
  HELLO = "HELLO",
  USER_ONLINE = "USER_ONLINE",
  USER_OFFLINE = "USER_OFFLINE",
}
