import {Component} from '@angular/core';
import {RouterOutlet} from '@angular/router';
import {CardAdminFieldComponent} from "./card-admin-field/card-admin-field.component";

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, CardAdminFieldComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.less'
})
export class AppComponent {
  title = 'frontend';
}
