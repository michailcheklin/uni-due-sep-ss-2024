import {Component} from '@angular/core';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {LoginService} from './../service/login.service';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {CookieService} from 'ngx-cookie-service';
import {UserService} from "../service/user.service";
import {UserOnlineStatusMessageType} from "../classes/user-online-status-message";


@Component(
{
  selector: 'app-login',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule, CommonModule],
  //providers: [CookieService],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})

export class LoginComponent
{
  username: string;
  password: string;
  fa: string;
  uid: number;
  errorMessage: string;
  show2FA: boolean;

  constructor(private loginService: LoginService, private router: Router, private biscuits:CookieService,
              private userService:UserService)
  {
    this.username = '';
    this.password = '';
    this.fa = '';
    this.uid = -1;
    this.errorMessage = '';
    this.show2FA = false;
  }

  loginCheck(username: string, password: string)
  {
    this.loginService.loginCheck_S(username, password).subscribe(
      (response:any) =>
      {
        if (typeof response === 'number')
        {
          this.uid = response;
          this.show2FA = true;
        }
      },
      error =>
      {
        this.errorMessage = error;
        setTimeout(() => this.errorMessage = '', 3000);
      }
    );
  }

  verify2FA(verificationCode: string) {
    this.loginService.verify2FA_S(this.uid, verificationCode).subscribe(
      response =>
        {
          if (response.userId == this.uid)
          {
            this.biscuits.set("UUID", this.uid.toString(), undefined, "/");
            console.log("user in");
            this.router.navigate(['/friends']);
            this.userService.setOnlineStatus(this.uid, UserOnlineStatusMessageType.EINGELOGGT).subscribe();
          }
          else
          {
            this.show2FA = false;
            this.errorMessage = 'Login failed';
            setTimeout(() => {
              this.errorMessage = '';
              this.router.navigate(['/']);
            }, 3000);
          }
      },
      error => {
        this.show2FA = false;
        this.errorMessage = error;
        setTimeout(() => {
          this.errorMessage = '';
          this.router.navigate(['/']);
        }, 3000);
      }
    );
  }}
