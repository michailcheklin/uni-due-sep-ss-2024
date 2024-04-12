import { Component } from '@angular/core';
import { RefreshTableService } from './data/refresh-table.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css'],
  providers: [RefreshTableService]
})
export class AppComponent {
  title = 'frontend';



  //constructor(service:RefreshTableService) { }

}
