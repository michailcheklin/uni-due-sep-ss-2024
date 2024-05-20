import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { LoginService } from './../service/login.service';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
<<<<<<< HEAD
import { CookieService } from 'ngx-cookie-service';
=======
>>>>>>> origin/main



@Component(
{
  selector: 'app-login',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule, CommonModule],
<<<<<<< HEAD
  //providers: [CookieService],
=======
>>>>>>> origin/main
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})

export class LoginComponent
{
  username: string;
  password: string;
  fa: string;
<<<<<<< HEAD
  uid: number;
  errorMessage: string;
  show2FA: boolean;

  constructor(private loginService: LoginService, private router: Router, private biscuits:CookieService)
  {
    this.username = '';
    this.password = '';
    this.fa = '';
    this.uid = -1;
=======
  errorMessage: string;
  show2FA: boolean;

  constructor(private loginService: LoginService, private router: Router)
  {
    this.username ='';
    this.password='';
    this.fa= '';
>>>>>>> origin/main
    this.errorMessage = '';
    this.show2FA = false;
  }
  
  loginCheck(username: string, password: string)
  {
    this.loginService.loginCheck_S(username, password).subscribe(
<<<<<<< HEAD
      (response:any) =>
      {
        if (typeof response === 'number')
        {
          this.uid = response;
=======
      response =>
      {
        if (response.success)
        {
>>>>>>> origin/main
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
<<<<<<< HEAD
  
  verify2FA(verificationCode: string) {
    this.loginService.verify2FA_S(this.uid, verificationCode).subscribe(
      response =>
        {
          if (response.userId == this.uid)
          {
            this.biscuits.set("UUID", this.uid.toString(), undefined, "/");
            console.log("user in");
=======

  verify2FA(faCode: string) {
    this.loginService.verify2FA_S(faCode).subscribe(
      response =>
        {
          if (response.success)
          {
>>>>>>> origin/main
            this.router.navigate(['/friends']);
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
<<<<<<< HEAD
  }}
=======
  }
}
>>>>>>> origin/main
