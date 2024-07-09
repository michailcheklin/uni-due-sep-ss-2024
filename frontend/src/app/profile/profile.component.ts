import {Component, Inject, OnInit} from '@angular/core';
import {NgIf, NgStyle} from "@angular/common";
import {User} from "../classes/user";
import {UserService} from "../service/user.service";
import {CookieService} from "ngx-cookie-service";
import {ActivatedRoute, Router, RouterLink, RouterLinkActive} from "@angular/router";
import {
  MAT_DIALOG_DATA,
  MatDialog,
  MatDialogClose,
  MatDialogContent,
  MatDialogRef,
  MatDialogTitle,
} from '@angular/material/dialog';
import {FormsModule} from "@angular/forms";
import {DuellService} from '../service/duell.service';
import {GSocketMessage, GSocketMessageType} from "../classes/gsocket-message";
import {WebsocketService} from "../service/websocket.service";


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
export class ProfileComponent implements OnInit{

  pictureEditVisible = false;
  userData: User = new User("2", "Testuser");
  profilePicture: File | null = null;
  imageStyleData = {"background-image": ""};
  selectedImage: number = 0;
  dialogRef: MatDialogRef<any> | undefined;
  uuid: string = "";
  selectedUserID:number = -1;

  constructor(
    private userService: UserService,
    private cookies: CookieService,
    private route: ActivatedRoute,
    private duellService: DuellService,
    private webSocketService: WebsocketService,
    public dialog: MatDialog,
    public router: Router
  ) {
    this.webSocketService.connect().subscribe(msg => this.handleMsg(msg))
  }

  ngOnInit() {
    this.uuid = this.cookies.get("UUID");
    this.route.paramMap.subscribe(params => {
      const id = params.get('id');
      if (id !== null) {
        this.selectedUserID = +id;
      } else {
        this.selectedUserID = +this.uuid;
      }

    });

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
    let id = this.route.snapshot.paramMap.get('id') ?? this.uuid ?? '';
    console.log(this.route.snapshot.paramMap.get('id'))
    this.userService.getUserData(id).subscribe(data => {
      this.userData = data;
      this.imageStyleData["background-image"] = `url(${"../../assets/" + this.userData.profilBildPfad})`;
    });
    console.log(this.userData.id, this.uuid, this.userData.clan);
  }

  sendDuellRequest(userID: string) {
    userID = this.userData.id;
    this.duellService.sendDuellRequest(this.uuid, userID).subscribe({
      next: _ => this.dialogRef = this.openDialog(),
      error: err => alert("Du oder Dein Gegner erfüllen nicht die Voraussetzungen für ein Duell\n" + err)
    });
  }

  openDialog() {
    const timeout = 30000;
    const dialogRef = this.dialog.open(DuellChallengerDialog, {disableClose: true});

    dialogRef.afterOpened().subscribe(_ => {
      setTimeout(() => {
        dialogRef.close();
      }, timeout)
    })
    return dialogRef;
  }

  openFile() {
    console.log("Dialog geöffnet" + this.userData)
    document.querySelector("input")?.click();
  }
  startComputerDuell() {
    this.duellService.startComputerDuell(Number(this.uuid)).subscribe(() => this.router.navigate(["/duell"]))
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

  private handleMsg(msg: GSocketMessage) {
    switch (msg.type) {
      case GSocketMessageType.DUELL_ACCEPT:
        this.dialogRef?.close()
    }
  }
}

@Component({
  selector: 'duell-challenger-dialog',
  templateUrl: 'duell-challenger-dialog.html',
  styleUrl: 'profile.component.less',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, MatDialogClose],
})
export class DuellChallengerDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: User[]) {
  }

  count = 30;

  timeout = setInterval(() => {
    if (this.count > 0) {
      this.count -= 1;
    } else {
      clearInterval(this.timeout);
    }
  }, 1000);
}
