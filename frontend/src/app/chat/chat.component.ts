import { Component } from '@angular/core';
import { ChatwindowComponent } from './chatwindow/chatwindow.component';

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [ChatwindowComponent],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.less'
})
export class ChatComponent {

}
