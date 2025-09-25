import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController,
} from '@angular/common/http/testing';

import { GuestService, SearchCriteria } from './guest';
import { Guest } from '../../../shared/models/guest.model';
import { environment } from '../../../../environments/environment';

describe('GuestService', () => {
  let service: GuestService;
  let httpMock: HttpTestingController;
  const apiUrl = `${environment.apiUrl}/guest`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [GuestService],
    });
    service = TestBed.inject(GuestService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should create a guest via POST', () => {
    const newGuest: Omit<Guest, 'id'> = { name: 'João da Silva', document: '111', phone: '222' };
    const mockResponse: Guest = { id: 1, ...newGuest };

    service.createGuest(newGuest).subscribe((guest) => {
      expect(guest).toEqual(mockResponse);
    });

    const req = httpMock.expectOne(apiUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newGuest);
    req.flush(mockResponse);
  });

  it('should find guests by name via GET with query params', () => {
    const mockGuests: Guest[] = [{ id: 1, name: 'Ana', document: '123', phone: '456' }];
    const criteria: SearchCriteria = 'name';
    const value = 'Ana';

    service.findGuests(criteria, value).subscribe((guests) => {
      expect(guests).toEqual(mockGuests);
    });

    const req = httpMock.expectOne(`${apiUrl}?name=${value}`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuests);
  });

  it('should get checked-in guests via GET', () => {
    const mockGuests: Guest[] = [{ id: 2, name: 'Carlos', document: '456', phone: '789' }];

    service.getCheckedInGuests().subscribe((guests) => {
      expect(guests).toEqual(mockGuests);
    });

    const req = httpMock.expectOne(`${apiUrl}/checked-in`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuests);
});


  it('should get pending check-in guests via GET', () => {
    const mockGuests: Guest[] = [{ id: 3, name: 'Mariana', document: '789', phone: '101' }];

    service.getPendingCheckInGuests().subscribe((guests) => {
      expect(guests).toEqual(mockGuests);
    });

    const req = httpMock.expectOne(`${apiUrl}/pending-check-in`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuests);
  });
});
