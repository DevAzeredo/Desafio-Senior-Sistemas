import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController,
} from '@angular/common/http/testing';

import { ReservationService } from './reservation';
import { Reservation } from '../../../shared/models/reservation.model';
import { environment } from '../../../../environments/environment';

describe('ReservationService', () => {
  let service: ReservationService;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/reservation`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReservationService],
    });
    service = TestBed.inject(ReservationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should get pending check-in reservations via GET', () => {
    const mockReservations: Reservation[] = [{ id: 1 }] as Reservation[];

    service.getPendingCheckIn().subscribe((reservations) => {
      expect(reservations.length).toBe(1);
      expect(reservations).toEqual(mockReservations);
    });

    const req = httpMock.expectOne(`${apiUrl}/pending-checkin`);
    expect(req.request.method).toBe('GET');
    req.flush(mockReservations);
  });

  it('should get in-house reservations via GET', () => {
    const mockReservations: Reservation[] = [{ id: 2 }] as Reservation[];

    service.getInhouse().subscribe((reservations) => {
      expect(reservations).toEqual(mockReservations);
    });

    const req = httpMock.expectOne(`${apiUrl}/in-house`);
    expect(req.request.method).toBe('GET');
    req.flush(mockReservations);
  });
  
  it('should get completed reservations via GET', () => {
    const mockReservations: Reservation[] = [{ id: 3 }] as Reservation[];

    service.getCompleted().subscribe((reservations) => {
      expect(reservations).toEqual(mockReservations);
    });

    const req = httpMock.expectOne(`${apiUrl}/completed`);
    expect(req.request.method).toBe('GET');
    req.flush(mockReservations);
  });
  
  it('should get cancelled reservations via GET', () => {
    const mockReservations: Reservation[] = [{ id: 4 }] as Reservation[];

    service.getCancelled().subscribe((reservations) => {
      expect(reservations).toEqual(mockReservations);
    });

    const req = httpMock.expectOne(`${apiUrl}/cancelled`);
    expect(req.request.method).toBe('GET');
    req.flush(mockReservations);
  });

  it('should create a reservation via POST', () => {
    const newReservation: Omit<Reservation, 'id' | 'guest' | 'totalValue' | 'status'> = {} as any;
    const mockResponse: Reservation = { id: 100 } as Reservation;

    service.createReservation(newReservation).subscribe((reservation) => {
      expect(reservation).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newReservation);
    req.flush(mockResponse);
  });
  
  it('should perform check-in via POST with reservationId param', () => {
    const reservationId = 123;
    const mockResponse: Reservation = { id: reservationId } as Reservation;

    service.checkin(reservationId).subscribe((response) => {
      expect(response).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(`${apiUrl}/checkIn?reservationId=${reservationId}`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toBeNull();
    req.flush(mockResponse);
  });

  it('should get checkout details via POST with reservationId param', () => {
    const reservationId = 123;
    const mockResponse: Reservation = { id: reservationId } as Reservation;

    service.getCheckoutDetails(reservationId).subscribe((response) => {
      expect(response).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(`${apiUrl}/checkout-details?reservationId=${reservationId}`);
    expect(req.request.method).toBe('GET');
    req.flush(mockResponse);
  });

  it('should perform checkout via POST with reservationId param', () => {
    const reservationId = 123;
    const mockResponse: Reservation = { id: reservationId } as Reservation;

    service.checkout(reservationId).subscribe((response) => {
      expect(response).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(`${apiUrl}/checkOut?reservationId=${reservationId}`);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should cancel a reservation via POST with reservationId param', () => {
    const reservationId = 123;
    const mockResponse: Reservation = { id: reservationId } as Reservation;

    service.cancel(reservationId).subscribe((response) => {
      expect(response).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(`${apiUrl}/cancel?reservationId=${reservationId}`);
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });
});