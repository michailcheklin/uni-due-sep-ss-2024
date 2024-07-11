import { Component, OnDestroy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Messages } from '../../classes/messages';
import { ChatRoom } from '../../classes/chat';
import { ChatService } from '../../service/chat.service';
import { CookieService } from 'ngx-cookie-service';
import { User } from '../../classes/user';
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
import { FriendServiceService } from '../../service/friend-service.service';
import { switchMap, interval, Subscription } from 'rxjs';




@Component({
  selector: 'app-chatwindow',
  standalone: true,
  imports: [FormsModule, CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './chatwindow.component.html',
  styleUrl: './chatwindow.component.less'
})
export class ChatwindowComponent {

  //CHATLIST
  chatlist: ChatRoom[]=[];
  //CHATLIST

  //FRIENDLIST
  friendsList: User[]=[new User("1", "friend"),new User("2", "friend2"),new User("3", "friend3"),new User("4", "friend4")];
  id: string="";
  chat: ChatRoom;
  //FRIENDLIST

  uuid: string= "";
  read: boolean = false;
  messages: Messages[] = [];
  newMessage: String="";
  editedMessage: String="";
  testMessage: Messages;
  selectedChat: number=-1;
  sender = 'Kot';

  intervalSubscription: Subscription | null = null;

  constructor(
    private chatService: ChatService, 
    private cookies: CookieService, 
    private friendsService: FriendServiceService, 
    private route: ActivatedRoute
  ){
    this.testMessage= new Messages("1","Moin was geht","1","1",false);
    this.chat = new ChatRoom("","",[]);
  }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.id = this.route.snapshot.paramMap.get('id') ?? this.uuid;
    this.refreshFriendList();
    this.refreshChatList();    

  }

  ngOnDestroy() {
    if (this.intervalSubscription) {
      this.intervalSubscription.unsubscribe();
    }
  }

    selectChat(chatId:number){
     this.selectedChat= chatId;
     //console.log(this.selectedChat);
     //this.getChat();

    if (this.intervalSubscription) {
      this.intervalSubscription.unsubscribe();
    }

    this.intervalSubscription = interval(1000).pipe(
      switchMap(async () => this.getChat())
    ).subscribe();
     }

  getChat(){
    let chatID = this.chatlist[this.selectedChat].chatRoomId;
    console.log(chatID);
    console.log(this.messages);
    this.chatService.fetchChatRoom(chatID, this.uuid).subscribe(chat => this.messages=chat);
     return;
    
  }

  sendMessage(){
    console.log(this.newMessage)
    console.log(this.selectedChat)
    this.chatService.sendMessage(this.chatlist[this.selectedChat].chatRoomId ,this.uuid, this.newMessage).subscribe(() => this.getChat());
  }

  editMessage(messageId: String){
    this.chatService.editMessage(messageId,this.uuid, this.editedMessage).subscribe(() => this.getChat());
  }

  deleteMessage(messageId: String){
    this.chatService.deleteMessage(messageId, this.uuid).subscribe(() => this.getChat());
  }

  //CHATLIST
  refreshChatList(){ 
    this.chatService.getChatRoomList(this.uuid).subscribe(chats => this.chatlist=chats);
  }
  //CHATLIST
    
  //FRIENDLIST
  createNewChat(){
    if(this.chat.chatName==="Clan-Chat"){
      alert("Reservierter Name, bitte verwende einen anderen Namen!")
    }else{
    this.chatService.createNewChat(this.chat.chatName, this.uuid, this.chat.participantList).subscribe(() => this.refreshChatList());
    }
  }

  refreshFriendList(){
    this.friendsService.getAllFriends(this.id, this.uuid).subscribe(friends => this.friendsList = friends);
  } 

  onCheckboxChange(event: Event, userId: string): void {
    const checkbox = event.target as HTMLInputElement;
    if (checkbox.checked) {
      this.chat.participantList.push(parseInt(userId));
    } else {
      const index = this.chat.participantList.indexOf(parseInt(userId));
      if (index > -1) {
        this.chat.participantList.splice(index, 1);
      }
    }
    console.log(this.chat.participantList)
  }
  //FRIENDLIST
  }

  