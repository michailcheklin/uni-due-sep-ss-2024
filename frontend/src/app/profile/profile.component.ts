import {Component} from '@angular/core';
import {NgIf} from "@angular/common";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {ActivatedRoute} from "@angular/router";
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    NgIf,
    FormsModule
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.less'
})
export class ProfileComponent {
  pictureEditVisible = false;
  id: string = "";
  userData: User = new User("1", "Franz");
  profilePicture: File | null = null;

  constructor(
    private userService: UserService,
    private cookies: CookieService,
    private route: ActivatedRoute
  ) {
  }

  ngOnInit() {
    let uuid = this.route.snapshot.paramMap.get('id') ?? this.cookies.get("UUID") ?? '';
    console.log(uuid);
    this.userService.getUserData(uuid).subscribe(data => {
      this.userData = data;
    });
    console.log(this.userData);
  }

  uploadProfilePicture(event: Event) {
    console.log("Profilbildauswahl geändert");
    this.profilePicture = ((event.target as HTMLInputElement).files as FileList)[0];
    if (this.profilePicture) {
      this.userService.sendProfilePicture(this.profilePicture).subscribe()
    }
  }

  openFile() {
    console.log("Dialog geöffnet" + this.userData)
    document.querySelector("input")?.click();
  }
}
