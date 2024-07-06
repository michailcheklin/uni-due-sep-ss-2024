import { User } from "./user";

export class Clan {

    clanID: String;
    clanName: String;
    clan: User[]=[];

    constructor(clanName: String, clanID: String){
        this.clanName=clanName;
        this.clanID=clanID;
    }

}
