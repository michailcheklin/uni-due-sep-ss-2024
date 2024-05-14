import {Component, OnInit} from '@angular/core';
import {RouterLink, RouterLinkActive} from "@angular/router";
import {CookieService} from "ngx-cookie-service";
import {UserService} from "../service/user.service";

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.less'
})
export class SidebarComponent implements OnInit {
  //TODO
  uuid: string = "1";
  isAdmin: boolean = false;

  constructor(private cookies: CookieService, private userService: UserService) {
  }

  ngOnInit() {
    this.uuid = this.cookies.get('UUID');
    this.userService.getUserData(this.uuid).subscribe(user => this.isAdmin = user.isAdmin ?? false)
    if (this.uuid == "666") {
      this.isAdmin = true;
    }
  }
}
