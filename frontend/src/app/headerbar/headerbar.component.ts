import {Component, Inject} from '@angular/core';
import {CookieService} from "ngx-cookie-service";
import {WebsocketService} from '../service/websocket.service';
import {GSocketMessage, GSocketMessageType} from '../classes/gsocket-message';
import {Router} from "@angular/router";
import {MAT_DIALOG_DATA, MatDialog, MatDialogClose, MatDialogContent, MatDialogTitle,} from '@angular/material/dialog';
import {User} from '../classes/user';
import {DuellService} from '../service/duell.service';

@Component({
  selector: 'app-headerbar',
  standalone: true,
  imports: [],
  templateUrl: './headerbar.component.html',
  styleUrl: './headerbar.component.less'
})
export class HeaderbarComponent {

  constructor(
    private cookies: CookieService,
    private gSocketService: WebsocketService,
    public dialog: MatDialog,
    private duellService: DuellService,
    private router: Router) {
    this.gSocketService.connect().subscribe(msg => this.handleMessage(<GSocketMessage>msg));
  }

  public handleMessage(msg: GSocketMessage) {
    switch (msg.type) {
      case GSocketMessageType.DUELL_REQUEST:
        const user: User = JSON.parse(msg.content) as User
        console.log(user);
        this.openDialog(user.benutzername).afterClosed().subscribe(answer => {
          if (answer) {
            this.duellService.initializeDuell(user.id, this.cookies.get("UUID")).subscribe();
            this.dialog.open(DuellAcceptDialog, {disableClose: true}).afterClosed().subscribe(answer => {
              console.log(answer);
              if (answer) {
                this.router.navigate(['/duell']);
              }
            });
          }
        });
        break;
      case GSocketMessageType.DUELL_ACCEPT:
        this.dialog.open(DuellAcceptDialog, {disableClose: true}).afterClosed().subscribe(answer => {
          if (answer) {
            this.router.navigate(['/duell']);
          }
        });
        break;
      case GSocketMessageType.HELLO:
        this.gSocketService.sendMessage(new GSocketMessage(GSocketMessageType.HELLO, this.cookies.get("UUID")));
        break;
    }
  }

  openDialog(userName: String) {
    const timeout = 30000;
    const dialogRef = this.dialog.open(DuellRequestDialog, {data: userName, disableClose: true});

    dialogRef.afterOpened().subscribe(_ => {
      setTimeout(() => {
        dialogRef.close();
      }, timeout)
    })
    return dialogRef;
  }

  setCookie() {
    this.cookies.set("UUID", "1", undefined, "/");
  }
}

@Component({
  selector: 'duell-request-dialog',
  templateUrl: 'duell-request-dialog.html',
  styleUrl: 'headerbar.component.less',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, MatDialogClose],
})
export class DuellRequestDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: String) {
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

@Component({
  selector: 'duell-accept-dialog',
  templateUrl: 'duell-accept-dialog.html',
  styleUrl: 'headerbar.component.less',
  standalone: true,
  imports: [MatDialogTitle, MatDialogContent, MatDialogClose],
})
export class DuellAcceptDialog {
  constructor(@Inject(MAT_DIALOG_DATA) public data: User[]) {
  }
}
