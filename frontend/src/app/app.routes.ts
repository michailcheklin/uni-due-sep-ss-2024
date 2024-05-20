import {NgModule} from '@angular/core';
import {RouterModule, Routes} from '@angular/router';
import {LoginComponent} from './login/login.component';
import {SignUpComponent} from './sign-up/sign-up.component';
import {FriendsListComponent} from "./friends-list/friends-list.component";
<<<<<<< HEAD
import {DeckComponent} from './deck/deck.component';
=======
import { DeckComponent } from './deck/deck.component';
>>>>>>> origin/main
import {CardAdminFieldComponent} from "./card-admin-field/card-admin-field.component";
import {ProfileComponent} from "./profile/profile.component";

export const routes: Routes = [
  {path: '', component: LoginComponent},
  {path: 'friends/:id', component: FriendsListComponent},
<<<<<<< HEAD
  {path: 'friends', component: FriendsListComponent},
  {path: 'sign-up', component: SignUpComponent},
  {path: 'decks', component: DeckComponent},
  {path: 'admin', component: CardAdminFieldComponent},
  {path: 'profile/:id', component: ProfileComponent},
  {path: 'profile', component: ProfileComponent},
=======
  {path: 'sign-up', component: SignUpComponent},
  {path: 'decks' , component: DeckComponent},
  {path: 'admin', component: CardAdminFieldComponent},
  {path: 'profile/:id', component: ProfileComponent},
>>>>>>> origin/main
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
