import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, throwError, of } from 'rxjs';
import { catchError, map, tap } from 'rxjs/operators';
import { HttpParams } from '@angular/common/http';
import { User } from '../classes/user';

@Injectable({
  providedIn: 'root',
  
})

export class LoginService {
  // private backend_url: string;    // good practive, not yet added

  constructor(private http: HttpClient, private router: Router)
  { 
  // this.backend_url = "localhost:8080";
  }

  loginCheck_S(benutzername: string, passwort: string): Observable<any> {  
  let params = new HttpParams().set('benutzername', benutzername).set('passwort', passwort);
  return this.http.post('http://localhost:8080/benutzer/login', {}, {params: params})
    .pipe(
      catchError(error =>
      {
        return throwError('Login failed');
      })
    );
}


  handleResponse(response: any)
  {
    if (response.success)
    {
      this.router.navigate(['/friends']);
    }
    else
    {
      console.error(response.message);
    }
  }

  verify2FA_S(userId: number, verificationCode: string): Observable<any> {  
    let params = new HttpParams().set('userId', userId).set('verificationCode', verificationCode);
    return this.http.post('http://localhost:8080/benutzer/User/verify/', {}, {params: params})
      .pipe(
        catchError(error =>
        {
          return throwError('2FA verification failed');
        })
      );
  }


  signMeUp_S(
    new_user: User,
    password_anew: string
  ): Observable<any> {
    if (new_user.passwort !== password_anew) 
    {
      return throwError('Mismatched passwords, a grievous error to rectify!');
    }
    return this.http.post('http://localhost:8080/benutzer/registrieren', new_user, { observe: 'response' })
    .pipe(
      map(response => {
        if (response.status === 201) {
          return response.body;
        } else {
          throw new Error('Unexpected response code: ' + response.status);
        }
      }),
      catchError(error =>
      {
        const errorMessage = error.message || 'Ahoy! Sign-up failed :(';
        return throwError(errorMessage);
      }
      ),tap(() => {
        this.router.navigate(['/']);}
    ));
  }
}
