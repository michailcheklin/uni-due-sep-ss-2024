import {Component} from '@angular/core';
import {NgIf, NgStyle} from "@angular/common";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {ActivatedRoute, RouterLink, RouterLinkActive} from "@angular/router";
import {FormsModule} from "@angular/forms";

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [
    NgIf,
    FormsModule,
    RouterLinkActive,
    RouterLink,
    NgStyle
  ],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.less'
})
export class ProfileComponent {
  pictureEditVisible = false;
  userData: User = new User("1", "Testuser");
  profilePicture: File | null = null;
  imageStyleData = {"background-image": ""};
  selectedImage: number = 0;

  constructor(
    private userService: UserService,
    private cookies: CookieService,
    private route: ActivatedRoute
  ) {
  }

  ngOnInit() {
    this.refreshInfo()
  }

  changeProfilePicture(): void {
    this.selectedImage = (this.selectedImage + 1) % 3;
    let bildpfad = this.selectImage(this.selectedImage);
    this.userService.changeProfilePicture(bildpfad, this.userData.id ?? "-1").subscribe(() => this.refreshInfo());
  }

  getValidPath() {
    if (this.userData.profilBildPfad == null) {
      return "No_PP.jpg"
    } else {
      return this.userData.profilBildPfad;
    }
  }

  uploadProfilePicture(event: Event) {
    console.log("Profilbildauswahl geändert");
    this.profilePicture = ((event.target as HTMLInputElement).files as FileList)[0];
    if (this.profilePicture) {
      this.userService.sendProfilePicture(this.profilePicture).subscribe()
    }
  }

  refreshInfo() {
    let id = this.route.snapshot.paramMap.get('id') ?? this.cookies.get("UUID") ?? '';
    this.userService.getUserData(id).subscribe(data => {
      this.userData = data;
      this.imageStyleData["background-image"] = `url(${"../../assets/" + this.userData.profilBildPfad})`;
    });

  }

  openFile() {
    console.log("Dialog geöffnet" + this.userData)
    document.querySelector("input")?.click();
  }

  selectImage(n: number): string {
    switch (n) {
      case 0:
        return "No_PP.jpg";
      case 1:
        return "Witch.jpg";
      case 2:
        return "Peasant.jpg";
      default:
        return "No_PP.jpg";
    }
  }

}
