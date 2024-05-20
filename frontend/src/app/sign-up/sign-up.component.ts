import { Component } from '@angular/core';
import { LoginService } from '../service/login.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { User } from '../classes/user';
<<<<<<< HEAD
import { Router } from '@angular/router';
=======
>>>>>>> origin/main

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

<<<<<<< HEAD
  constructor(private loginService: LoginService, private router: Router)
=======
  constructor(private loginService: LoginService)
>>>>>>> origin/main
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
<<<<<<< HEAD
    if (!nickname || !firstname || !lastname || !birthdate || !email || !password || !password_anew)
    {
      this.errorMessage = 'By the saints! All fields must be filled, lest progress be halted. Attend to this matter with haste!';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    let nicknameRegex = /^[a-zA-Z0-9_]{4,}$/;
    if (!nicknameRegex.test(nickname))
    {
      this.errorMessage = 'Verily, thy nickname must equal or exceed 4 characters, bearing solely letters, digits, and underscores!';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    if (firstname.length < 2 || lastname.length < 2)
    {
      this.errorMessage = 'The names of first and last should be of length two or greater. Attend to this matter promptly.';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    let birthdateDate = new Date(birthdate);
    let minDate = new Date('1930-01-01');
    let maxDate = new Date('2014-12-31');
    if (birthdateDate < minDate)
    {
      this.errorMessage = 'Thy date of birth must postdate 1950. We seek not dinosaurs among us!';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }
    if (birthdateDate > maxDate)
    {
      this.errorMessage = 'Thy date of birth must come afore the age of smartphones and selfies(2015). Adjust, unless ye be a pirate infant from the past.';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }

    let emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email))
    {
      this.errorMessage = 'Hark! Thou hath entered an email of malformed shape. Rectify its form to proceed.';
      setTimeout(() => this.errorMessage = '', 5000);
      return;
    }
    
    let passwordRegex = /^(?=.*[A-Z])(?=.*\d)(?=.*[^\w\d\s]).{8,}$/;
    if (!passwordRegex.test(password))
    {
      this.errorMessage = "Aye! Thy password must needs be eight characters long, with an uppercase letter, a digit, and a special character! 'Tis the watchman's command, lest intruders breach thy defenses.";
      setTimeout(() => this.errorMessage = '', 6000);
      return;
    }
    
    if (password !== password_anew)
    {
      this.errorMessage = 'Mismatched passwords, a grievous error to rectify!';
      setTimeout(() => this.errorMessage = '', 4000);
      return;
    }

=======
>>>>>>> origin/main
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
<<<<<<< HEAD
      response =>
        {
          if (response.status === 201)
          {
            this.router.navigate(['/login']);
          }
        }
    ,
=======
      response => this.loginService.handleResponse(response),
>>>>>>> origin/main
      error => {this.errorMessage = error;
        setTimeout(() => this.errorMessage = '', 4000);}
    );
  }
}
