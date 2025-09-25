import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatButtonModule } from '@angular/material/button';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Reservation } from '../../../../shared/models/reservation.model';
import { ArrayToDatePipe } from '../../../../shared/pipes/array-to-date-pipe';

export interface CheckoutDialogData {
  reservation: Reservation;
}

@Component({
  selector: 'app-checkout-dialog',
  standalone: true,
  imports: [
    MatDialogModule,
    MatButtonModule,
    MatListModule,
    MatIconModule,
    CurrencyPipe,
    DatePipe
  ],
  templateUrl: './checkout-dialog.html',
  styleUrls: ['./checkout-dialog.scss']
})
export class CheckoutDialogComponent {
  constructor(
    public dialogRef: MatDialogRef<CheckoutDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: CheckoutDialogData
  ) {}

  onConfirm(): void {
    this.dialogRef.close(true);
  }

  onCancel(): void {
    this.dialogRef.close(false);
  }
}