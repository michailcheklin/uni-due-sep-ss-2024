import { Component, OnInit } from '@angular/core';
import { Clan } from '../classes/clan';
import { User } from '../classes/user';
import { ClanService } from '../service/clan.service';
import { FormsModule } from '@angular/forms';
import { CookieService } from 'ngx-cookie-service';
import { Messages } from '../classes/messages';
import { ChatService } from '../service/chat.service';
import { UserService } from '../service/user.service';

@Component({
  selector: 'app-clan',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './clan.component.html',
  styleUrl: './clan.component.less'
})
export class ClanComponent implements OnInit {

  allClans: Clan[] = []
  myClan: Clan = new Clan()
  newClanName: String = "";
  uuid: string = "";
  userData: User = new User("2", "Testuser");

  //CLAN-CHAT
  messages: Messages[] = [];
  newMessage: String="";
  editedMessage: String="";
  selectedChat: number=-1;
  sender = 'Kot';
  //CLAN-CHAT
  

  constructor(
    private clanService: ClanService, 
    private cookies: CookieService,
    private chatService: ChatService,
    private userService: UserService
  ){

  }
  ngOnInit() {
    this.uuid = this.cookies.get("UUID");
    this.refreshClanList();
    this.refreshUserInfo()
  }

  refreshClanList(){
    this.clanService.getAllClans().subscribe(allClans => {
      this.allClans=allClans;
      console.log(this.allClans)
    })
    
  }

  refreshUserInfo(){
    this.userService.getUserData(this.uuid).subscribe(data => {
      this.userData=data
      console.log(data)
    });
  }

  joinClan(clanId: String){
    console.log(clanId)
    this.clanService.benutzerHinzufuegen(this.uuid, clanId).subscribe(() => {
      this.refreshUserInfo();
      //this.getClanByName();
    })
  }

  getClanByName(){
    this.clanService.getClanByName(this.userData.clan).subscribe(clan => this.myClan=clan)
  }

  createClan(){
    this.clanService.erstelleClan(this.newClanName, this.uuid).subscribe(() => this.refreshClanList())
  }

  //CLAN-CHAT

  createNewChat(){
    //this.chatService.createNewChat("Clan-Chat", this.uuid,  ).subscribe();
  }

  sendMessage(){
    console.log(this.newMessage)
    console.log(this.selectedChat)
    //this.chatService.sendMessage(this.chatlist[this.selectedChat].chatRoomId ,this.uuid, this.newMessage).subscribe(() => this.getChat());
  }

  editMessage(messageId: String){
   //this.chatService.editMessage(messageId,this.uuid, this.editedMessage).subscribe(() => this.getChat());
  }

  deleteMessage(messageId: String){
    //this.chatService.deleteMessage(messageId, this.uuid).subscribe(() => this.getChat());
  }
  //CLAN-CHAT

}
