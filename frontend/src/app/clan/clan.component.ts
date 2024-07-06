import { Component, OnInit } from '@angular/core';
import { Clan } from '../classes/clan';
import { User } from '../classes/user';
import { ClanService } from '../service/clan.service';
import { FormsModule } from '@angular/forms';
import { CookieService } from 'ngx-cookie-service';
import { Messages } from '../classes/messages';
import { ChatService } from '../service/chat.service';

@Component({
  selector: 'app-clan',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './clan.component.html',
  styleUrl: './clan.component.less'
})
export class ClanComponent implements OnInit {

  allClans: Clan[] = [new Clan("aids", "1"), new Clan("aids2", "2"), new Clan("aids3", "3")]
  myClan: User[] = []
  newClanName: String = "";
  uuid: String = "";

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
    private chatService: ChatService){

  }
  ngOnInit() {
    this.uuid = this.cookies.get("UUID");
    this.refreshClanList();
  }

  refreshClanList(){
    this.clanService.getAllClans().subscribe(allClans => this.allClans=allClans);
  }

  joinClan(){

  }

  createClan(){
    this.clanService.erstelleClan(this.newClanName, this.uuid).subscribe(() => this.refreshClanList())
  }

  //CLAN-CHAT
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
