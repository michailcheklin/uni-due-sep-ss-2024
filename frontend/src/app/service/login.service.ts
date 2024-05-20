import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, throwError, of } from 'rxjs';
<<<<<<< HEAD
import { catchError, map, tap } from 'rxjs/operators';
import { HttpParams } from '@angular/common/http';
=======
import { catchError } from 'rxjs/operators';
>>>>>>> origin/main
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

<<<<<<< HEAD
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
=======
  loginCheck_S(username: string, password: string): Observable<any> {
    const response = {
      success: true,
      message: 'Login successful'
    };
  
    return of(response);

/*    return this.http.post('http://localhost:8080/loginCheck_B', { username, password })
      .pipe(
        catchError(error =>
        {
          return throwError('Login failed');
        })
      );
*/
  }
>>>>>>> origin/main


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

<<<<<<< HEAD
  verify2FA_S(userId: number, verificationCode: string): Observable<any> {  
    let params = new HttpParams().set('userId', userId).set('verificationCode', verificationCode);
    return this.http.post('http://localhost:8080/benutzer/User/verify/', {}, {params: params})
=======
  verify2FA_S(faCode: string): Observable<any>
  {
    return this.http.post('http://localhost:8080/verify2FA_B', { faCode })
>>>>>>> origin/main
      .pipe(
        catchError(error =>
        {
          return throwError('2FA verification failed');
        })
      );
  }

<<<<<<< HEAD

=======
>>>>>>> origin/main
  signMeUp_S(
    new_user: User,
    password_anew: string
  ): Observable<any> {
    if (new_user.passwort !== password_anew) 
    {
      return throwError('Mismatched passwords, a grievous error to rectify!');
    }
<<<<<<< HEAD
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
=======
    return this.http.post('http://localhost:8080/registrieren', 
    {
      new_user   
    })
      .pipe(
        catchError(error => {
          return throwError('Ahoy! Sign-up failed :(');
        })
      );
>>>>>>> origin/main
  }
}
