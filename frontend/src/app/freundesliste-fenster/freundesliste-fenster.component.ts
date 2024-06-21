import { Component, OnInit } from '@angular/core';
import { FriendServiceService } from '../service/friend-service.service';
import { User } from '../classes/user';

@Component({
  selector: 'app-freundesliste-fenster',
  standalone: true,
  imports: [],
  templateUrl: './freundesliste-fenster.component.html',
  styleUrl: './freundesliste-fenster.component.less'
})
export class FreundeslisteFensterComponent implements OnInit {

  friendsList: User[]=[];

  constructor (private friendsService: FriendServiceService){

  }

  ngOnInit() {
      
  }

  refreshFriendsList(){
    //this.friendsService.getAllFriends.subscribe();
  }




}
