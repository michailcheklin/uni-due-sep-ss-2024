import {Component, HostListener, OnInit} from '@angular/core';
import {Router, RouterOutlet} from '@angular/router';
import {CardAdminFieldComponent} from "./card-admin-field/card-admin-field.component";
import {HeaderbarComponent} from "./headerbar/headerbar.component";
import {SidebarComponent} from "./sidebar/sidebar.component";
import {CardGeneratorComponent} from "./card-generator/card-generator.component";
import {ProfileComponent} from "./profile/profile.component";
import {CommonModule} from '@angular/common';
import {DeckComponent} from './deck/deck.component';
import {CookieService} from "ngx-cookie-service";
import {UserService} from "./service/user.service";
import {UserOnlineStatusMessageType} from "./classes/user-online-status-message";


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, CardAdminFieldComponent, HeaderbarComponent, SidebarComponent, CardGeneratorComponent, ProfileComponent, DeckComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.less'
})
export class AppComponent implements OnInit{
  title = 'frontend';
  uuid:string = "-1";

  constructor(public router: Router, private cookies:CookieService, private userService:UserService) {

  }

  ngOnInit(){
    this.uuid = this.cookies.get("UUID");
  }

  @HostListener('window:beforeunload', [ '$event' ])
  unloadHandler(event:Event) {

    this.uuid = this.cookies.get("UUID");
    this.userService.setOnlineStatus((this.uuid as unknown as number), UserOnlineStatusMessageType.AUSGELOGGT).subscribe();
    debugger;

    console.log(`Benutzer mit ID ${this.uuid} loggte sich aus`);
    debugger;

    this.cookies.delete("UUID");
  }


}
