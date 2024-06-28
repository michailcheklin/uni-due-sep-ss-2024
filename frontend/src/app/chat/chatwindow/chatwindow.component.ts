import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Messages } from '../../classes/messages';
import { ChatRoom } from '../../classes/chat';
import { ChatService } from '../../service/chat.service';
import { CookieService } from 'ngx-cookie-service';




@Component({
  selector: 'app-chatwindow',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './chatwindow.component.html',
  styleUrl: './chatwindow.component.less'
})
export class ChatwindowComponent {

  //CHATLIST
  chatlist: ChatRoom[]=[new ChatRoom("1","Test1",[1,2,3]), new ChatRoom("2","Test2",[1,2,3]), new ChatRoom("3","Test3",[1,2,3]), new ChatRoom("4","Test4",[1,2,3])];
  //CHATLIST

  chatId = 1;
  sender = 'John Doe';
  text = '';

  uuid: String= "";
  read: boolean = false;
  messages: Messages[] = [new Messages("1","Moin was geht","1","1",false), new Messages("2","Nix bei dir","1","2",false)];
  newMessage: String="";
  testMessage: Messages;
  selectedChat: String="";

  constructor(private chatService: ChatService, private cookies: CookieService
  ){
    this.testMessage= new Messages("1","Moin was geht","1","1",false);
  }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.refreshChatList();    
  }

    //selectChat(chatId:String){
    // this.selectedChat= chatId;
    // console.log("Vor intervall")
    // setInterval(() => console.log("Getting messsages for "+chatId), 1000);
    // }

  refreshChat(chatId: String){
    
    this.selectedChat=chatId;
    this.chatService.fetchChatRoom(chatId, this.uuid).subscribe(chat => this.messages=chat);
    
  }

  sendMessage(){
    console.log(this.newMessage)
    console.log(this.selectedChat)
    this.chatService.sendMessage(this.selectedChat ,this.uuid, this.newMessage).subscribe(() => this.chatService.fetchChatRoom(this.selectedChat, this.uuid).subscribe(chat => this.messages=chat));
  }

  editMessage(messageId: String){
    this.chatService.editMessage(messageId,this.uuid, this.newMessage).subscribe();
  }

  deleteMessage(messageId: String){
    this.chatService.deleteMessage(messageId, this.uuid).subscribe();
  }

  //CHATLIST
  refreshChatList(){ 
    this.chatService.getChatRoomList(this.uuid).subscribe(chats => this.chatlist=chats);
  }
  //CHATLIST
    
  }

  