import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Guest } from '../../../shared/models/guest.model';
import { environment } from '../../../../environments/environment';

export type SearchCriteria = 'name' | 'document' | 'phone';

@Injectable({
  providedIn: 'root'
})
export class GuestService {
  private readonly apiUrl = `${environment.apiUrl}/guest`; 
  private http = inject(HttpClient);

  createGuest(guest: Omit<Guest, 'id'>): Observable<Guest> {
    return this.http.post<Guest>(this.apiUrl, guest);
  }

  findGuests(criteria: SearchCriteria, value: string): Observable<Guest[]> {
    const params = new HttpParams().set(criteria, value);
    return this.http.get<Guest[]>(this.apiUrl, { params });
  }

  getCheckedInGuests(): Observable<Guest[]> {
    return this.http.get<Guest[]>(`${this.apiUrl}/checked-in`);
  }

  getPendingCheckInGuests(): Observable<Guest[]> {
    return this.http.get<Guest[]>(`${this.apiUrl}/pending-check-in`);
  }
}