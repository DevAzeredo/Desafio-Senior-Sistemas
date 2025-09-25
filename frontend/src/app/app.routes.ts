import { Routes } from '@angular/router';
import { GuestComponent } from './features/guest/guest/guest';
import { ReservationComponent } from './features/reservation/reservation/reservation';

export const routes: Routes = [
     { path: '', redirectTo: 'guests', pathMatch: 'full' },
     { path: 'guests', component: GuestComponent },
     { path: 'reservations', component: ReservationComponent },
];
