import { Component, OnInit } from '@angular/core';
import { DuellService } from '../service/duell.service';
import { LivestreamService } from '../service/livestream.service';

@Component({
  selector: 'app-livestream-list',
  standalone: true,
  imports: [],
  templateUrl: './livestream-list.component.html',
  styleUrl: './livestream-list.component.less'
})
export class LivestreamListComponent implements OnInit {

  allStreams: number[] = [];

  constructor(private duellService: DuellService, private livestreamService: LivestreamService) {

  }
  ngOnInit(): void {
    this.livestreamService.getAllStreams().subscribe(streams => this.allStreams = streams)
  }
  watchStream(duellId: number) {
    this.livestreamService.connect(duellId).subscribe(msg => console.log(msg));
  }

}
