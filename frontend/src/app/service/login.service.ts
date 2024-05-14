import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, throwError, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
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

  verify2FA_S(faCode: string): Observable<any>
  {
    return this.http.post('http://localhost:8080/verify2FA_B', { faCode })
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
    return this.http.post('http://localhost:8080/registrieren', 
    {
      new_user   
    })
      .pipe(
        catchError(error => {
          return throwError('Ahoy! Sign-up failed :(');
        })
      );
  }
}
