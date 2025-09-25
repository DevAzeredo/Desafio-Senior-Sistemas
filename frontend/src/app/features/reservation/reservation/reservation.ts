import { Component, OnInit, inject } from '@angular/core';
import { AsyncPipe } from '@angular/common';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatTabsModule } from '@angular/material/tabs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { catchError, filter, Observable, of, switchMap, tap } from 'rxjs';

import { Reservation } from '../../../shared/models/reservation.model';
import { ReservationService } from '../services/reservation';
import { ReservationListComponent } from '../components/reservation-list/reservation-list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ReservationFormComponent } from '../components/reservation-form/reservation-form';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ConfirmationDialogComponent } from '../../../shared/components/confirmation-dialog/confirmation-dialog';
import { CheckoutDialogComponent } from '../components/checkout-dialog/checkout-dialog';

@Component({
  selector: 'app-reservation',
  standalone: true,
  imports: [
    AsyncPipe,
    MatTabsModule,
    MatButtonModule,
    MatIconModule,
    ReservationListComponent,
    MatProgressSpinnerModule,
    MatSnackBarModule,
    MatDialogModule,
  ],
  templateUrl: './reservation.html',
  styleUrl: './reservation.scss',
})
export class ReservationComponent implements OnInit {
  private reservationService = inject(ReservationService);
  private dialog = inject(MatDialog);
  private snackBar = inject(MatSnackBar);

  protected pendingCheckIn$!: Observable<Reservation[]>;
  protected completed$!: Observable<Reservation[]>;
  protected inhouse$!: Observable<Reservation[]>;
  protected cancelled$!: Observable<Reservation[]>;

  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    const handleError = (error: any) => {
      console.error('Erro ao buscar reservas:', error);
      return of([]);
    };

    this.pendingCheckIn$ = this.reservationService
      .getPendingCheckIn()
      .pipe(catchError(handleError));
    this.inhouse$ = this.reservationService
      .getInhouse()
      .pipe(catchError(handleError));
    this.completed$ = this.reservationService
      .getCompleted()
      .pipe(catchError(handleError));
    this.cancelled$ = this.reservationService
      .getCancelled()
      .pipe(catchError(handleError));
  }

  private showFeedback(
    message: string,
    panelClass: 'success-snackbar' | 'error-snackbar'
  ): void {
    this.snackBar.open(message, 'Fechar', {
      duration: 5000,
      horizontalPosition: 'right',
      verticalPosition: 'top',
      panelClass: [panelClass],
    });
  }

  handleCheckin(reservationId: number): void {
    const dialogRef = this.dialog.open(ConfirmationDialogComponent, {
      width: '400px',
      data: {
        title: 'Confirmar Check-in',
        message:
          'Deseja confirmar o check-in para esta reserva? Esta ação não pode ser desfeita.',
      },
    });

    dialogRef.afterClosed().subscribe((confirmed) => {
      if (confirmed) {
        this.reservationService.checkin(reservationId).subscribe({
          next: () => {
            this.showFeedback(
              'Check-in realizado com sucesso!',
              'success-snackbar'
            );
            this.loadData();
          },
          error: (err) => {
            console.error('Falha ao fazer check-in', err);
            const errorMessage =
              err.error?.message || 'Erro ao realizar o check-in.';
            this.showFeedback(errorMessage, 'error-snackbar');
          },
        });
      }
    });
  }

  handleCancel(reservationId: number): void {
    const dialogRef = this.dialog.open(ConfirmationDialogComponent, {
      width: '400px',
      data: {
        title: 'Cancelar Reserva',
        message:
          'Você tem certeza que deseja cancelar esta reserva? Esta ação não pode ser desfeita.',
      },
    });

    dialogRef.afterClosed().subscribe((confirmed) => {
      if (confirmed) {
        this.reservationService.cancel(reservationId).subscribe({
          next: () => {
            this.showFeedback(
              'Reserva cancelada com sucesso.',
              'success-snackbar'
            );
            this.loadData();
          },
          error: (err) => {
            console.error('Falha ao cancelar reserva', err);
            const errorMessage =
              err.error?.message || 'Erro ao cancelar a reserva';
            this.showFeedback(errorMessage, 'error-snackbar');
          },
        });
      }
    });
  }
  handleCheckout(reservationId: number): void {
    this.reservationService
      .getCheckoutDetails(reservationId)
      .pipe(
        switchMap((reservationDetails) => {
          const dialogRef = this.dialog.open(CheckoutDialogComponent, {
            width: '500px',
            data: { reservation: reservationDetails },
          });
          return dialogRef.afterClosed();
        }),
        filter((confirmed) => !!confirmed),
        switchMap(() => this.reservationService.checkout(reservationId))
      )
      .subscribe({
        next: () => {
          this.showFeedback(
            'Check-out realizado com sucesso!',
            'success-snackbar'
          );
          this.loadData();
        },
        error: (err) => {
          console.error('Falha ao obter detalhes ou fazer check-out', err);
          const errorMessage =
            err.error?.message || 'Erro ao processar o check-out.';
          this.showFeedback(errorMessage, 'error-snackbar');
        },
      });
  }

  openReservationForm(): void {
    const dialogRef = this.dialog.open(ReservationFormComponent, {
      width: '600px ',
      height: '800px',
      disableClose: true,
    });
    dialogRef.afterClosed().subscribe((result) => {
      if (result) {
        this.reservationService.createReservation(result).subscribe({
          next: () => {
            this.showFeedback(
              'Reserva criada com sucesso!',
              'success-snackbar'
            );
            this.loadData();
          },
          error: (err) => {
            console.error('Erro ao criar reserva:', err);
            this.showFeedback('Erro ao criar a reserva.', 'error-snackbar');
          },
        });
      }
    });
  }
}
