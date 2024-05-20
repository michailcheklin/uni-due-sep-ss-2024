import {Component} from '@angular/core';
<<<<<<< HEAD
import {NgIf, NgStyle} from "@angular/common";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
=======
import {NgIf} from "@angular/common";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {ActivatedRoute} from "@angular/router";
>>>>>>> origin/main
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    NgIf,
<<<<<<< HEAD
    FormsModule,
    RouterLinkActive,
    RouterLink,
    NgStyle
=======
    FormsModule
>>>>>>> origin/main
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.less'
})
export class ProfileComponent {
  pictureEditVisible = false;
  id: string = "";
<<<<<<< HEAD
  userData: User = new User("1", "Testuser");
  profilePicture: File | null = null;
  imageStyleData = {"background-image": "url(../../assets/Witch.jpg)"};
=======
  userData: User = new User("1", "Franz");
  profilePicture: File | null = null;
>>>>>>> origin/main

  constructor(
    private userService: UserService,
    private cookies: CookieService,
    private route: ActivatedRoute
  ) {
  }

  ngOnInit() {
    let uuid = this.route.snapshot.paramMap.get('id') ?? this.cookies.get("UUID") ?? '';
<<<<<<< HEAD
    this.userService.getUserData(uuid).subscribe(data => {
      this.userData = data;
    });
    this.imageStyleData["background-image"] = `url(${this.getProfilePicture()})`
=======
    console.log(uuid);
    this.userService.getUserData(uuid).subscribe(data => {
      this.userData = data;
    });
    console.log(this.userData);
>>>>>>> origin/main
  }

  uploadProfilePicture(event: Event) {
    console.log("Profilbildauswahl geändert");
    this.profilePicture = ((event.target as HTMLInputElement).files as FileList)[0];
    if (this.profilePicture) {
      this.userService.sendProfilePicture(this.profilePicture).subscribe()
    }
  }

<<<<<<< HEAD
  getProfilePicture() {
    return "../../assets/Witch.jpg";
  }

=======
>>>>>>> origin/main
  openFile() {
    console.log("Dialog geöffnet" + this.userData)
    document.querySelector("input")?.click();
  }
}
