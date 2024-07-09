import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SignUpComponent } from './sign-up/sign-up.component';
import { FriendsListComponent } from "./friends-list/friends-list.component";
import { DeckComponent } from './deck/deck.component';
import { CardAdminFieldComponent } from "./card-admin-field/card-admin-field.component";
import { ProfileComponent } from "./profile/profile.component";
import { DuellComponent } from "./duell/duell.component";
import { LootboxenComponent } from './lootboxen/lootboxen.component';
import { ChatComponent } from './chat/chat.component';
import { LoginComponent } from './login/login.component';
import { TournierComponent } from './tournier/tournier.component';
import { LeaderboardComponent } from "./leaderboard/leaderboard.component";
import { LivestreamListComponent } from './livestream-list/livestream-list.component';
import {DuelStatsComponent} from "./duel-stats/duel-stats.component";
import {DuellHistoryComponent} from "./duel-history/duel-history.component";
import { ClanComponent } from './clan/clan.component';

export const routes: Routes = [
  {path: '', component: LoginComponent},
  {path: 'friends/:id', component: FriendsListComponent},
  {path: 'friends', component: FriendsListComponent},
  {path: 'sign-up', component: SignUpComponent},
  {path: 'decks', component: DeckComponent},
  {path: 'admin', component: CardAdminFieldComponent},
  {path: 'profile/:id', component: ProfileComponent},
  {path: 'profile', component: ProfileComponent},
  {path: 'duell', component: DuellComponent},
  {path: 'lootboxen', component: LootboxenComponent},
  {path: 'chats', component: ChatComponent},
  {path: 'leaderboard', component: LeaderboardComponent},
  {path: 'turnier', component: TournierComponent},
  {path: 'livestream', component: LivestreamListComponent },
  {path: 'duel-stats/:number', component:DuelStatsComponent},
  {path: 'clan', component: ClanComponent},
  {path: 'duel-history/:number', component: DuellHistoryComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
