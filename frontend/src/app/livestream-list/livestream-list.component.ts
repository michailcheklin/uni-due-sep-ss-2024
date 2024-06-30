import { Component, OnInit } from '@angular/core';
import { DuellService } from '../service/duell.service';
import { LivestreamService } from '../service/livestream.service';
import { DuellComponent } from "../duell/duell.component";

@Component({
    selector: 'app-livestream-list',
    standalone: true,
    templateUrl: './livestream-list.component.html',
    styleUrl: './livestream-list.component.less',
    imports: [DuellComponent]
})
export class LivestreamListComponent implements OnInit {

  allStreams: number[] = [];
  selectedStream: number = -1;

  constructor(private duellService: DuellService, private livestreamService: LivestreamService) {

  }
  ngOnInit(): void {
    this.livestreamService.getAllStreams().subscribe(streams => this.allStreams = streams)
  }
  watchStream(duellId: number) {
    this.selectedStream = duellId;
  }

}
