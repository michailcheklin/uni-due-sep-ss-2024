import { HttpClient} from '@angular/common/http';
import { Injectable } from '@angular/core';
import { ChatRoom } from '../classes/chat';
import { Messages } from '../classes/messages';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private backend_url: string;

  constructor(private httpClient: HttpClient) {
    this.backend_url= "localhost:8080/chat/";
   }

  public getChatRoomList(uuid: String){
    return this.httpClient.get<ChatRoom[]>("http://" + this.backend_url + "getList/" + uuid);
  }

  public sendMessage(chatRoomId: String, uuid: String, message: String){
    return this.httpClient.post("http://"+ this.backend_url + "sendMessage/"+ chatRoomId + "?sessionId=" + uuid + "&message=" + message, {} , {responseType: "text"});
  }

  public fetchChatRoom(chatRoomId: String, uuid: String){
    return this.httpClient.get<Messages[]>("http://"+ this.backend_url + "fetch/"+ chatRoomId + "/" + uuid);
  }

  public createNewChat(chatName: String, uuid: String, participants: number[]){
    return this.httpClient.post("http://"+ this.backend_url + "create/"+ chatName + "/" + uuid, participants, {responseType: "text"});
  }

  public editMessage(messageId: String, uuid: String, newMessage: String){
    return this.httpClient.post("http://"+ this.backend_url + "editMessage/" + messageId + "?sessionId=" + uuid + "&newMessage=" + newMessage , {}, {responseType: "text"}) ;
  }

  public deleteMessage(messageId: String, uuid: String){
    return this.httpClient.post("http://"+ this.backend_url + "deleteMessage/" + messageId + "?sessionId=" + uuid, {} , {responseType: "text"});
  }

  public addUserToChatRoom(chatRoomId: String, uuid: String){
    return this.httpClient.post("http://"+ this.backend_url + "addUser?chatRoomId=" + chatRoomId + "&userId=" + uuid, {})
  }
}
