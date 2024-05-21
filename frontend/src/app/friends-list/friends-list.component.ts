import {Component, OnInit} from '@angular/core';
import {FormsModule} from "@angular/forms";
import {User} from "../classes/user";
import {FriendServiceService} from "../service/friend-service.service";
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
import {CookieService} from "ngx-cookie-service";
import {UserService} from "../service/user.service";

@Component({
    selector: 'app-friends-list',
    standalone: true,
    imports: [
        FormsModule,
        RouterLink,
        RouterLinkActive
    ],
    templateUrl: './friends-list.component.html',
    styleUrl: './friends-list.component.less'
})
export class FriendsListComponent implements OnInit {
    friendSearch: string = "";
    friendListVisible: boolean = true;
    friendsList: User[] = [];
    friendRequests: User[] = [];
    friendRequestIds: string[] = [];
    uuid: string = "";
    id: string = ""
    isAdmin: boolean = false;

    constructor(
        private friendsService: FriendServiceService,
        private userService: UserService,
        private route: ActivatedRoute,
        private cookies: CookieService
    ) {
    }

    ngOnInit() {
        this.uuid = this.cookies.get('UUID');
        this.id = this.route.snapshot.paramMap.get('id') ?? this.uuid;
        this.refreshFriendList();
        this.userService.getUserData(this.uuid).subscribe(user => this.isAdmin = user.isAdmin ?? false);
    }

    refreshFriendList() {
        this.friendsService.getAllFriends(this.id, this.uuid).subscribe(friends => this.friendsList = friends);
        this.friendsService.getAllRequests(this.id).subscribe(requests => {
            this.friendRequestIds = requests;
            this.getFriendRequestUsers()
        });
    }

    changeVisibility() {
        if (this.uuid != this.id) {
            return;
        }
        this.friendListVisible = !this.friendListVisible;
        this.friendsService.changePrivacy(this.uuid, this.friendListVisible).subscribe(result => console.log(result));
    }

    getFriendRequestUsers() {
        this.friendRequests = [];
        if (this.uuid != this.id) {
            return;
        }
        for (let requesterID of this.friendRequestIds) {
            this.userService.getUserData(requesterID).subscribe(user => this.friendRequests.push(user));
        }
    }

    addFriend() {
        this.friendsService.addFriend(this.uuid, this.friendSearch).subscribe(() => this.refreshFriendList());

    }

    denyFriendRequest(friendID: string | undefined) {
        if (!friendID) {
            return;
        }
        this.friendsService.denyFriendRequest(this.uuid, friendID).subscribe(() => this.refreshFriendList())

    }

    removeFriend(friendId: string | undefined) {
        if (!friendId) {
            return;
        }
        this.friendsService.removeFriend(this.uuid, friendId).subscribe(() => this.refreshFriendList());

    }

    duelFriend(friendId: string | undefined) {
        if (!friendId) {
            return;
        }
        this.friendsService.initiateDuel(this.uuid, friendId).subscribe();
    }

    acceptFriendRequest(id: string | undefined) {
        console.log(id)
        if (!id) {
            return;
        }
        this.friendsService.acceptFriendRequest(this.uuid, id).subscribe();
        this.refreshFriendList()
    }
}
