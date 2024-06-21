import { Component, OnInit } from '@angular/core';
import { FriendServiceService } from '../../service/friend-service.service';
import { User } from '../../classes/user';
import { CookieService } from 'ngx-cookie-service';
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../service/chat.service';
import { ChatRoom } from '../../classes/chat';

@Component({
  selector: 'app-friendlist',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, FormsModule],
  templateUrl: './friendlist.component.html',
  styleUrl: './friendlist.component.less'
})
export class FriendlistComponent implements OnInit {
[x: string]: any;
  friendsList: User[]=[new User("1", "friend"),new User("2", "friend2"),new User("3", "friend3"),new User("4", "friend4")];
  uuid: string="";
  id: string="";
  chat: ChatRoom;

  constructor(
    private cookies: CookieService,
    private route: ActivatedRoute,
    private friendsService: FriendServiceService,
    private chatService: ChatService
  ) {
    this.chat = new ChatRoom("","",[]);
  }
  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.id = this.route.snapshot.paramMap.get('id') ?? this.uuid;
    this.refreshFriendList();
  }

  createNewChat(){
    this.chatService.createNewChat(this.chat.chatName, this.uuid, this.chat.participantList).subscribe();
  }

  

  refreshFriendList() {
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

}

