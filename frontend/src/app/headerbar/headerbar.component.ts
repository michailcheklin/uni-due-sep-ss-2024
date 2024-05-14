import { Component } from '@angular/core';
import {CookieService} from "ngx-cookie-service";

@Component({
  selector: 'app-headerbar',
  standalone: true,
  imports: [],
  templateUrl: './headerbar.component.html',
  styleUrl: './headerbar.component.less'
})
export class HeaderbarComponent {
  constructor(private cookies: CookieService) {
  }

  setCookie() {
    this.cookies.set("UUID", "1", undefined , "/");
  }
}
