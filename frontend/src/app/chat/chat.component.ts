import { Component } from '@angular/core';
import { ChatwindowComponent } from './chatwindow/chatwindow.component';
import { FriendlistComponent } from './friendlist/friendlist.component';
@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [ChatwindowComponent, FriendlistComponent],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.less'
})
export class ChatComponent {

}
