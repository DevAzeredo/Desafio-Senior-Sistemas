import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Reservation } from '../../../../shared/models/reservation.model';
import { ArrayToDatePipe } from '../../../../shared/pipes/array-to-date-pipe';

@Component({
  selector: 'app-reservation-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatIconModule,ArrayToDatePipe],
  templateUrl: './reservation-list.html',
  styleUrl: './reservation-list.scss'
})
export class ReservationListComponent {
  @Input({ required: true }) reservations: Reservation[] = [];
  @Input() status: 'PENDING' | 'ACTIVE' | 'COMPLETED' | 'CANCELLED' = 'PENDING';

  @Output() onCheckin = new EventEmitter<number>();
  @Output() onCheckout = new EventEmitter<number>();
  @Output() onCancel = new EventEmitter<number>();

  displayedColumns: string[] = ['guestName', 'checkInDate', 'checkOutDate', 'totalValue', 'actions'];

  ngOnInit(): void {
    if (this.status === 'COMPLETED' || this.status === 'CANCELLED') {
      this.displayedColumns = ['guestName', 'checkInDate', 'checkOutDate', 'totalValue'];
    }
  }
}