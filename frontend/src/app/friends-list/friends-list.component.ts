import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {User} from "../classes/user";
import {FriendServiceService} from "../service/friend-service.service";
<<<<<<< HEAD
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
=======
import {ActivatedRoute} from "@angular/router";
>>>>>>> origin/main
import {CookieService} from "ngx-cookie-service";

@Component({
  selector: 'app-friends-list',
  standalone: true,
  imports: [
<<<<<<< HEAD
    FormsModule,
    RouterLink,
    RouterLinkActive
=======
    FormsModule
>>>>>>> origin/main
  ],
  templateUrl: './friends-list.component.html',
  styleUrl: './friends-list.component.less'
})
export class FriendsListComponent implements OnInit {
  friendSearch: string = "";
<<<<<<< HEAD
  friendsList: User[] = [new User("55", "Testfreund")];
  friendRequests: User[] = [new User("5", "Testanfrage")];
=======
  friendsList: User[] = [];
  friendRequests: User[] = [new User("5", "Daniel")];
>>>>>>> origin/main
  uuid: string = "";
  id: string = ""

  constructor(
    private friendsService: FriendServiceService,
    private route: ActivatedRoute,
    private cookies: CookieService
  ) {
  }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.id = this.route.snapshot.paramMap.get('id') ?? this.uuid;
    this.refreshFriendList();
  }

  refreshFriendList() {
    this.friendsService.getAllFriends(this.uuid, this.id).subscribe(friends => this.friendsList = friends);
    this.friendsService.getAllRequests(this.uuid).subscribe(requests => this.friendRequests = requests);
  }

  addFriend() {
<<<<<<< HEAD
    this.friendsService.addFriend(this.uuid, this.friendSearch).subscribe(_ => this.refreshFriendList());
=======
    this.friendsService.addFriend(this.uuid, this.friendSearch);
    this.refreshFriendList();
>>>>>>> origin/main
  }

  denyFriendRequest(friendID: string | undefined) {
    if (!friendID) {
      return;
    }
    this.friendsService.denyFriendRequest(this.uuid, friendID)
    this.refreshFriendList();
  }

  removeFriend(friendId: string | undefined) {
    if (!friendId) {
      return;
    }
    this.friendsService.removeFriend(this.uuid, friendId);
    this.refreshFriendList();
  }

  duelFriend(friendId: string | undefined) {
    if (!friendId) {
      return;
    }
    this.friendsService.initiateDuel(this.uuid, friendId);
  }

  acceptFriendRequest(id: string | undefined) {
    if (!id) {
      return;
    }
<<<<<<< HEAD
    this.friendsService.acceptFriendRequest(this.uuid, id);
=======
    this.friendsService.acceptFriendRequest(this.uuid,id);
>>>>>>> origin/main
  }
}
