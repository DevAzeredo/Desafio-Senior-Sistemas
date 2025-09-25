// src/app/features/reservation/services/reservation.service.ts
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Reservation } from '../../../shared/models/reservation.model';
import { environment } from '../../../../environments/environment';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  private readonly apiUrl = `${environment.apiUrl}/reservation`;
  private http = inject(HttpClient);

  createReservation(
    reservation: Omit<Reservation, 'id' | 'guest' | 'totalValue' | 'status'>
  ): Observable<Reservation> {
    return this.http.post<Reservation>(this.apiUrl, reservation);
  }

  checkin(reservationId: number): Observable<Reservation> {
    const params = { reservationId: reservationId.toString() };
    return this.http.post<Reservation>(`${this.apiUrl}/checkIn`, null, {
      params,
    });
  }

  getCheckoutDetails(reservationId: number): Observable<Reservation> {
    const params = { reservationId: reservationId.toString() };
    return this.http.get<Reservation>(`${this.apiUrl}/checkout-details`, {
      params,
    });
  }
  checkout(reservationId: number): Observable<Reservation> {
    const params = { reservationId: reservationId.toString() };
    return this.http.post<Reservation>(`${this.apiUrl}/checkOut`, null, {
      params,
    });
  }

  cancel(reservationId: number): Observable<Reservation> {
    const params = { reservationId: reservationId.toString() };
    return this.http.post<Reservation>(`${this.apiUrl}/cancel`, null, {
      params,
    });
  }

  getPendingCheckIn(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/pending-checkin`);
  }

  getCompleted(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/completed`);
  }
  getInhouse(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/in-house`);
  }

  getCancelled(): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(`${this.apiUrl}/cancelled`);
  }
}
