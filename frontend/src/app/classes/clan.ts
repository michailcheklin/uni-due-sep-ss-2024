import { User } from "./user";

export class Clan {


    clanName: String;
    clanID: String;
    clan: User[]=[];

    constructor(clanName: String, clanID: String){
        this.clanName=clanName;
        this.clanID=clanID;
    }

}
