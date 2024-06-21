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
  chatlist: ChatRoom[]=[new ChatRoom("1","Test1",[1,2,3])];
  //CHATLIST

  chatId = 1;
  sender = 'John Doe';
  text = '';

  uuid: String= "";
  read: boolean = false;
  messages: Messages[] = [new Messages("1","Moin was geht","1","1",false), new Messages("2","Nix bei dir","1","2",false)];
  newMessage: Messages

  constructor(private chatService: ChatService, private cookies: CookieService
  ){
    this.newMessage= new Messages("1","Moin was geht","1","1",false);
  }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.refreshChatList();
  }

  refreshChat(){
    this.chatService.fetchChatRoom("", this.uuid).subscribe(chat => this.messages=chat);
  }

  sendMessage(){
    
  }

  editMessage(){
    this.chatService.editMessage("",this.uuid, this.newMessage.message).subscribe();
  }

  deleteMessage(){
    this.chatService.deleteMessage("", this.uuid).subscribe();
  }

  //CHATLIST
  refreshChatList(){ 
    this.chatService.getChatRoomList(this.uuid).subscribe(chats => this.chatlist=chats);
  }
  //CHATLIST
    
  }

  