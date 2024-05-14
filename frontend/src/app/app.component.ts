import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {CardAdminFieldComponent} from "./card-admin-field/card-admin-field.component";
import {HeaderbarComponent} from "./headerbar/headerbar.component";
import {SidebarComponent} from "./sidebar/sidebar.component";
import {CardGeneratorComponent} from "./card-generator/card-generator.component";
import {ProfileComponent} from "./profile/profile.component";
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { DeckComponent } from './deck/deck.component';


@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, CardAdminFieldComponent, HeaderbarComponent, SidebarComponent, CardGeneratorComponent, ProfileComponent, DeckComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.less'
})
export class AppComponent {
  title = 'frontend';
  constructor(public router: Router) { }

}