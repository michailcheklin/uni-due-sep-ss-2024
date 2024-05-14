import { Component } from '@angular/core';
import { LoginService } from '../service/login.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { User } from '../classes/user';

@Component({
  selector: 'app-sign-up',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sign-up.component.html',
  styleUrl: './sign-up.component.css'
})
export class SignUpComponent {
  errorMessage: String;
  nickname: string;
  firstname: string;
  lastname: string;
  birthdate: Date;
  email: string;
  password: string;
  password_anew: string;
  new_user: User;

  constructor(private loginService: LoginService)
  {
    this.errorMessage = '';
    this.nickname = '';
    this.firstname = '';
    this.lastname = '';
    this.birthdate = new Date('0000-01-01');
    this.email = '';
    this.password = '';
    this.password_anew = '';
    this.new_user = new User('', '');

  }

  signMeUp(
    nickname: string,
    firstname: string,
    lastname: string,
    birthdate: Date,
    email: string,
    password: string,
    password_anew: string
  )
  {
    this.new_user.benutzername = nickname;
    this.new_user.vorname = firstname;
    this.new_user.nachname = lastname;
    this.new_user.email = email;
    this.new_user.geburtsdatum = birthdate;
    this.new_user.passwort = password;
    this.new_user.leaderboardPunkte = 0;
    this.new_user.sepCoins = 500;
    this.new_user.isAdmin = false;
    this.new_user.id = '';

    this.loginService.signMeUp_S(
      this.new_user,
      password_anew
    ).subscribe(
      response => this.loginService.handleResponse(response),
      error => {this.errorMessage = error;
        setTimeout(() => this.errorMessage = '', 4000);}
    );
  }
}
