import { Component } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { LoginService } from './../service/login.service';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';



@Component(
{
  selector: 'app-login',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule, CommonModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})

export class LoginComponent
{
  username: string;
  password: string;
  fa: string;
  errorMessage: string;
  show2FA: boolean;

  constructor(private loginService: LoginService, private router: Router)
  {
    this.username ='';
    this.password='';
    this.fa= '';
    this.errorMessage = '';
    this.show2FA = false;
  }
  
  loginCheck(username: string, password: string)
  {
    this.loginService.loginCheck_S(username, password).subscribe(
      response =>
      {
        if (response.success)
        {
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

  verify2FA(faCode: string) {
    this.loginService.verify2FA_S(faCode).subscribe(
      response =>
        {
          if (response.success)
          {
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
  }
}