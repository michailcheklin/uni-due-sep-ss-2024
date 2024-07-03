import { Component, OnInit } from '@angular/core';
import { Clan } from '../classes/clan';
import { User } from '../classes/user';
import { ClanService } from '../service/clan.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-clan',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './clan.component.html',
  styleUrl: './clan.component.less'
})
export class ClanComponent implements OnInit {

  allClans: Clan[]=[new Clan("aids", "1"), new Clan("aids2", "2"), new Clan("aids3", "3")]
  myClan: User[]=[]
  newClanName:String="";
  

  constructor(private clanService: ClanService){

  }
  ngOnInit() {
    
  }

  refreshClanList(){
    
  }

  joinClan(){

  }

  createClan(){

  }

}
