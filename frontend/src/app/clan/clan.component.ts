import { Component, OnInit } from '@angular/core';
import { Clan } from '../classes/clan';
import { User } from '../classes/user';
import { ClanService } from '../service/clan.service';
import { FormsModule } from '@angular/forms';
import { CookieService } from 'ngx-cookie-service';
import { Messages } from '../classes/messages';
import { ChatService } from '../service/chat.service';
import { UserService } from '../service/user.service';
import { ChatRoom } from '../classes/chat';
import { switchMap, interval, Subscription } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';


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

  chatList: ChatRoom[] = []
  initChat: number[] = []

  intervalSubscription: Subscription | null = null;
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
    this.userService.getUserData(this.uuid).subscribe(data => {
      this.userData=data;
      this.clanService.getClanByName(this.userData.clan).subscribe(clan => {
        this.myClan=clan
        if(this.myClan){
        this.intervalSubscription = interval(1000).pipe(
          switchMap(async () => this.getChat())
        ).subscribe();
      }
      })
    })
    
  }

  ngOnDestroy() {
    console.log("Intervall stop")
    if (this.intervalSubscription) {
      this.intervalSubscription.unsubscribe();
    }
  }

  refreshClanList(){
    this.clanService.getAllClans().subscribe({
      next: allClans => {
      this.allClans=allClans;
      console.log(this.allClans)
    },
    error: (err:HttpErrorResponse) => {
      console.log(err)
    }
  })
    
  }

  refreshUserInfo(){
    console.log("Userdaten anfragen")
    this.userService.getUserData(this.uuid).subscribe(data => {
      this.userData=data
      console.log(data)
    });
  }

  joinClan(clanId: String){
    console.log(clanId)
    this.clanService.benutzerHinzufuegen(this.uuid, clanId).subscribe(() => {
      this.userService.getUserData(this.uuid).subscribe(data => {
        this.userData=data;
        this.clanService.getClanByName(this.userData.clan).subscribe(clan => {
          console.log(clan)
          this.myClan=clan;
          this.chatService.addUserToChatRoom(this.myClan.clanChatId, this.uuid).subscribe(() => {
            this.intervalSubscription = interval(1000).pipe(
              switchMap(async () => this.getChat())
            ).subscribe();
          })
        })
      })
    })
  }

  getClanByName(){
    console.log(this.userData.clan)
    this.clanService.getClanByName(this.userData.clan).subscribe(clan => {
      this.myClan=clan
      console.log(clan)
    })
  }
 

  createClan(){
    console.log("erstelle clan", this.myClan)
    this.clanService.erstelleClan(this.newClanName, this.uuid).subscribe({
      next: () => {
      console.log("1.subscribe erstelle clan")
      this.userService.getUserData(this.uuid).subscribe(data => {
        console.log("2.subscribe getUserData", data)
        this.userData=data
        this.clanService.getAllClans().subscribe(allClans => {
          console.log("3.subscribe getAllClans")
          this.allClans=allClans;
          this.clanService.getClanByName(this.userData.clan).subscribe(clan => {
            console.log("4.subscribe getClanByName", this.userData.clan, clan)
            this.myClan=clan;
            this.chatService.createNewChat("Clan-Chat", this.uuid, this.initChat).subscribe(chatId => {
              console.log("5.subscribe createNewChat", chatId)
              this.clanService.postChatId(chatId, this.myClan.clandID).subscribe(() =>  {
                console.log("6.subscribe postChatId", chatId, this.myClan.clandID)
                this.clanService.getClanByName(this.userData.clan).subscribe(data=> {
                  this.myClan=data
                  this.intervalSubscription = interval(1000).pipe(
                    switchMap(async () => this.getChat())
                  ).subscribe();
                })
              });
            })
          })
        })
      })
    },
    error: (err: HttpErrorResponse) => {
      alert("Dieser Name ist bereits vergeben! Bitte wähle einen anderen Namen für deinen Clan.");
    }})
  }

  postChatId(){
    let clanChatId: String="";
    for(let i=0; i<this.chatList.length; i++){
      if(this.chatList[i].chatName==="Clan-Chat"){
        clanChatId=this.chatList[i].chatRoomId;
      }
    }

    this.clanService.postChatId(clanChatId , this.myClan.clandID).subscribe()
  }

  //CLAN-CHAT

  getChat(){
    console.log(this.myClan.clanChatId, this.uuid)
    this.chatService.fetchChatRoom(this.myClan.clanChatId, this.uuid).subscribe(chat => this.messages=chat);
  }
  sendMessage(){
    console.log(this.newMessage)
    console.log(this.myClan.clanChatId)
    this.chatService.sendMessage(this.myClan.clanChatId ,this.uuid, this.newMessage).subscribe(() => this.getChat());
  }

  editMessage(messageId: String){
   this.chatService.editMessage(messageId,this.uuid, this.editedMessage).subscribe(() => this.getChat());
  }

  deleteMessage(messageId: String){
    this.chatService.deleteMessage(messageId, this.uuid).subscribe(() => this.getChat());
  }

  addUserToChatRoom(){
    this.chatService.addUserToChatRoom(this.myClan.clanChatId, this.uuid).subscribe();
  }
  //CLAN-CHAT

}
