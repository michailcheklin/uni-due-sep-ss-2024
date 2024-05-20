import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { FormsModule, ReactiveFormsModule } from '@angular/forms'; // Import FormsModule
import { CookieService } from 'ngx-cookie-service';
import { CommonModule } from '@angular/common';
import { AppComponent } from './app.component';
import { SignUpComponent } from './sign-up/sign-up.component'; // Assuming SignUpComponent is in 'sign-up' folder
import { LoginComponent } from './login/login.component';
import { LoginService } from './service/login.service';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    SignUpComponent
  ],
  imports: [
    BrowserModule,
    FormsModule,
    ReactiveFormsModule,
    CommonModule,
    CookieService
  ],
<<<<<<< HEAD
  providers: [LoginService, CookieService],
=======
  providers: [LoginService],
>>>>>>> origin/main
  bootstrap: [AppComponent]
})
export class AppModule { }
