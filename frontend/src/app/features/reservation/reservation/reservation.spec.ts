import {
  ComponentFixture,
  TestBed,
  fakeAsync,
  tick,
} from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';

import { ReservationComponent } from './reservation';
import { ReservationService } from '../services/reservation';
import { Reservation } from '../../../shared/models/reservation.model';

const mockReservationService = {
  getPendingCheckIn: () => of([]),
  getInhouse: () => of([]),
  getCompleted: () => of([]),
  getCancelled: () => of([]),
  checkin: (id: number) => of({} as Reservation),
  cancel: (id: number) => of({} as Reservation),
  checkout: (id: number) => of({} as Reservation),
  createReservation: (data: any) => of({} as Reservation),
  getCheckoutDetails: (id: number) => of({} as Reservation),
};

const mockSnackBar = {
  open: jasmine.createSpy('open'),
};

const mockDialog = {
  open: jasmine.createSpy('open'),
};

describe('ReservationComponent', () => {
  let component: ReservationComponent;
  let fixture: ComponentFixture<ReservationComponent>;
  let reservationService: ReservationService;
  let dialog: MatDialog;
  let snackBar: MatSnackBar;

  let loadDataSpy: jasmine.Spy;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservationComponent, NoopAnimationsModule],
      providers: [
        { provide: ReservationService, useValue: mockReservationService },
      ],
    })
      .overrideProvider(MatDialog, { useValue: mockDialog })
      .overrideProvider(MatSnackBar, { useValue: mockSnackBar })
      .compileComponents();

    fixture = TestBed.createComponent(ReservationComponent);
    component = fixture.componentInstance;

    reservationService = TestBed.inject(ReservationService);
    dialog = TestBed.inject(MatDialog);
    snackBar = TestBed.inject(MatSnackBar);

    loadDataSpy = spyOn(component as any, 'loadData').and.callThrough();

    mockDialog.open.calls.reset();
    mockSnackBar.open.calls.reset();

    fixture.detectChanges(); 
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should call loadData on initialization', () => {
    expect(loadDataSpy).toHaveBeenCalled();
  });

  describe('handleCheckin', () => {
    beforeEach(() => {
        loadDataSpy.calls.reset();
    });

    it('should perform check-in when confirmation dialog is confirmed', fakeAsync(() => {
      const reservationId = 123;
      spyOn(reservationService, 'checkin').and.returnValue(of({} as Reservation));
      const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
      mockDialog.open.and.returnValue(dialogRefSpyObj);

      component.handleCheckin(reservationId);
      tick();

      expect(mockDialog.open).toHaveBeenCalled();
      expect(reservationService.checkin).toHaveBeenCalledWith(reservationId);
      expect(mockSnackBar.open).toHaveBeenCalledWith('Check-in realizado com sucesso!', 'Fechar', jasmine.any(Object));
      expect(loadDataSpy).toHaveBeenCalled();
    }));

    it('should NOT perform check-in when confirmation dialog is cancelled', () => {
      const reservationId = 123;
      spyOn(reservationService, 'checkin');
      const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(false), close: null });
      mockDialog.open.and.returnValue(dialogRefSpyObj);

      component.handleCheckin(reservationId);

      expect(reservationService.checkin).not.toHaveBeenCalled();
      expect(mockSnackBar.open).not.toHaveBeenCalled();
    });

    it('should show an error snackbar if check-in fails', fakeAsync(() => {
      const reservationId = 123;
      const errorResponse = { error: { message: 'Check-in is only allowed for PENDING reservations.' } };
      spyOn(reservationService, 'checkin').and.returnValue(throwError(() => errorResponse));
      const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
      mockDialog.open.and.returnValue(dialogRefSpyObj);

      component.handleCheckin(reservationId);
      tick();

      expect(reservationService.checkin).toHaveBeenCalledWith(reservationId);
      expect(mockSnackBar.open).toHaveBeenCalledWith('Check-in is only allowed for PENDING reservations.', 'Fechar', jasmine.any(Object));
    }));
  });

  describe('handleCancel', () => {
    beforeEach(() => {
        loadDataSpy.calls.reset();
    });

    it('should perform cancellation when confirmation dialog is confirmed', fakeAsync(() => {
        const reservationId = 456;
        spyOn(reservationService, 'cancel').and.returnValue(of({} as Reservation));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCancel(reservationId);
        tick();

        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.cancel).toHaveBeenCalledWith(reservationId);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Reserva cancelada com sucesso.', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).toHaveBeenCalled();
    }));

    it('should NOT perform cancellation when confirmation dialog is cancelled', fakeAsync(() => {
        const reservationId = 456;
        spyOn(reservationService, 'cancel');
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(false), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCancel(reservationId);
        tick();

        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.cancel).not.toHaveBeenCalled();
        expect(mockSnackBar.open).not.toHaveBeenCalled();
    }));

    it('should show an error snackbar if cancellation fails', fakeAsync(() => {
        const reservationId = 456;
        const errorResponse = { error: { message: 'Cannot cancel an in-house reservation.' } };
        spyOn(reservationService, 'cancel').and.returnValue(throwError(() => errorResponse));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCancel(reservationId);
        tick();

        expect(reservationService.cancel).toHaveBeenCalledWith(reservationId);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Cannot cancel an in-house reservation.', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).not.toHaveBeenCalled();
    }));
  });

  describe('handleCheckout', () => {
     beforeEach(() => {
        loadDataSpy.calls.reset();
    });

    it('should perform checkout when checkout dialog is confirmed', fakeAsync(() => {
        const reservationId = 789;
        spyOn(reservationService, 'getCheckoutDetails').and.returnValue(of({} as Reservation));
        spyOn(reservationService, 'checkout').and.returnValue(of({} as Reservation));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCheckout(reservationId);
        tick();

        expect(reservationService.getCheckoutDetails).toHaveBeenCalledWith(reservationId);
        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.checkout).toHaveBeenCalledWith(reservationId);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Check-out realizado com sucesso!', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).toHaveBeenCalled();
    }));

    it('should NOT perform checkout when checkout dialog is dismissed', fakeAsync(() => {
        const reservationId = 789;
        spyOn(reservationService, 'getCheckoutDetails').and.returnValue(of({} as Reservation));
        spyOn(reservationService, 'checkout');
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(false), close: null }); // Retorna false
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCheckout(reservationId);
        tick();

        expect(reservationService.getCheckoutDetails).toHaveBeenCalledWith(reservationId);
        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.checkout).not.toHaveBeenCalled(); 
    }));

    it('should show an error snackbar if getting checkout details fails', fakeAsync(() => {
        const reservationId = 789;
        const errorResponse = { error: { message: 'Reservation not found.' } };
        spyOn(reservationService, 'getCheckoutDetails').and.returnValue(throwError(() => errorResponse));
        spyOn(reservationService, 'checkout');

        component.handleCheckout(reservationId);
        tick();

        expect(reservationService.getCheckoutDetails).toHaveBeenCalledWith(reservationId);
        expect(mockDialog.open).not.toHaveBeenCalled(); 
        expect(reservationService.checkout).not.toHaveBeenCalled();
        expect(mockSnackBar.open).toHaveBeenCalledWith('Reservation not found.', 'Fechar', jasmine.any(Object));
    }));

    it('should show an error snackbar if checkout call fails', fakeAsync(() => {
        const reservationId = 789;
        const errorResponse = { error: { message: 'Payment pending.' } };
        spyOn(reservationService, 'getCheckoutDetails').and.returnValue(of({} as Reservation));
        spyOn(reservationService, 'checkout').and.returnValue(throwError(() => errorResponse));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(true), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.handleCheckout(reservationId);
        tick();

        expect(reservationService.checkout).toHaveBeenCalledWith(reservationId);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Payment pending.', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).not.toHaveBeenCalled();
    }));
  });

  describe('openReservationForm', () => {
    beforeEach(() => {
        loadDataSpy.calls.reset();
    });

    const mockCompleteFormData = {
    guests: [], 
    withVehicle: false,
    plannedCheckinDate: [2025, 11, 10, 14, 0, 0], 
    plannedCheckoutDate: [2025, 11, 15, 12, 0, 0],
};
    it('should create a reservation when form is submitted with data', fakeAsync(() => {
        spyOn(reservationService, 'createReservation').and.returnValue(of({} as Reservation));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(mockCompleteFormData), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.openReservationForm();
        tick();

        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.createReservation).toHaveBeenCalledWith(mockCompleteFormData);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Reserva criada com sucesso!', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).toHaveBeenCalled();
    }));

    it('should NOT create a reservation when form is dismissed', fakeAsync(() => {
        spyOn(reservationService, 'createReservation');
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(null), close: null }); // Returns null
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.openReservationForm();
        tick();

        expect(mockDialog.open).toHaveBeenCalled();
        expect(reservationService.createReservation).not.toHaveBeenCalled();
    }));

    it('should show an error snackbar if reservation creation fails', fakeAsync(() => {
        const errorResponse = { error: { message: 'Room not available.' } };
        spyOn(reservationService, 'createReservation').and.returnValue(throwError(() => errorResponse));
        const dialogRefSpyObj = jasmine.createSpyObj({ afterClosed: of(mockCompleteFormData), close: null });
        mockDialog.open.and.returnValue(dialogRefSpyObj);

        component.openReservationForm();
        tick();

        expect(reservationService.createReservation).toHaveBeenCalledWith(mockCompleteFormData);
        expect(mockSnackBar.open).toHaveBeenCalledWith('Erro ao criar a reserva.', 'Fechar', jasmine.any(Object));
        expect(loadDataSpy).not.toHaveBeenCalled();
    }));
});
});