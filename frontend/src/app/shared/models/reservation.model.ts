import { Guest } from './guest.model';

export enum ReservationStatus {
  PENDING = 'PENDING',
  ACTIVE = 'ACTIVE',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED'
}

export interface Reservation {
  id?: number;
  plannedCheckinDate: number[];
  plannedCheckoutDate: number[];
  actualCheckinDate?: number;
  actualCheckoutDate?: number;
  status: ReservationStatus;
  withVehicle: boolean;
  plannedTotalAmount?: number;
  actualTotalAmount?: number;
  guests: Guest[];
}