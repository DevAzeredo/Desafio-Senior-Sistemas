import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Guest } from '../../../../shared/models/guest.model';

@Component({
  selector: 'app-guest-list',
  standalone: true,
  imports: [MatTableModule, MatButtonModule, MatIconModule],
  templateUrl: './guest-list.html',
  styleUrl: './guest-list.scss'
})
export class GuestListComponent {
  @Input({ required: true }) guests: Guest[] = [];
  @Output() edit = new EventEmitter<Guest>();

  displayedColumns: string[] = ['name', 'document', 'phone'];

}