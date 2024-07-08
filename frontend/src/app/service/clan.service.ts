import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Clan } from '../classes/clan';

@Injectable({
  providedIn: 'root'
})
export class ClanService {
  private backend_url: string;

  constructor(private httpClient: HttpClient) {
    this.backend_url= "http://localhost:8080/clan";
   }
  
  
  public erstelleClan(clanName: String, uuid: String){
    return this.httpClient.post(this.backend_url + "/erstelleClan?clanName=" + clanName + "&userId="+ uuid, {}, {responseType: "text"})
  }

  public benutzerHinzufuegen(uuid: String, clanId: String){
    return this.httpClient.post(this.backend_url + "/benutzerHinzufuegen?userId=" + uuid + "&clandId="+ clanId, {})
  }

  public getAllClans(){
    return this.httpClient.get<Clan[]>(this.backend_url + "/alleClans")
  }

  public getClanByName(clanName:String){
    return this.httpClient.get<Clan>(this.backend_url + "/clanByName?clanName=" + clanName)
  }

  public postChatId(chatId: String, clanId: String){
    return this.httpClient.post(this.backend_url + "/chat?chatId=" + chatId + "&clanId=" + clanId, {})
  }

}
