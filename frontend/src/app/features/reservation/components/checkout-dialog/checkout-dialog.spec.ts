import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';

import { CheckoutDialogComponent, CheckoutDialogData } from './checkout-dialog';
import { ArrayToDatePipe } from '../../../../shared/pipes/array-to-date-pipe';
import { Reservation, ReservationStatus } from '../../../../shared/models/reservation.model';

registerLocaleData(localePt);

const mockDialogRef = {
  close: jasmine.createSpy('close')
};

const mockDialogData: CheckoutDialogData = {
  reservation: {
    id: 201,
    guests: [{ name: 'Maria Oliveira', document: '333.444.555-66', phone: '555-0202' }],
    actualCheckinDate:  new Date(2025, 8, 23, 9, 15).getTime() / 1000, 
    plannedCheckoutDate: [2025, 9, 25, 11, 0],
    actualTotalAmount: 450.00,
    status: ReservationStatus.ACTIVE,
    withVehicle: false,
    plannedCheckinDate: [],
    actualCheckoutDate: new Date(2025, 8, 23, 21, 30).getTime() / 1000 
  }
};

describe('CheckoutDialogComponent', () => {
  let component: CheckoutDialogComponent;
  let fixture: ComponentFixture<CheckoutDialogComponent>;

  beforeEach(async () => {
    mockDialogRef.close.calls.reset();

    await TestBed.configureTestingModule({
      imports: [
        CheckoutDialogComponent,
        ArrayToDatePipe,
        NoopAnimationsModule
      ],
      providers: [
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: MAT_DIALOG_DATA, useValue: mockDialogData },
        { provide: LOCALE_ID, useValue: 'pt-BR' }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the correct reservation data from MAT_DIALOG_DATA', () => {
    const compiled = fixture.nativeElement as HTMLElement;

    const listItems = compiled.querySelectorAll('.mdc-list-item');

    const guestName = listItems[0]?.querySelector('.mdc-list-item__secondary-text');
    const checkinDate = listItems[1]?.querySelector('.mdc-list-item__secondary-text');
    const checkoutDate = listItems[2]?.querySelector('.mdc-list-item__secondary-text');
    const totalAmount = listItems[3]?.querySelector('.mdc-list-item__secondary-text strong');

    expect(guestName?.textContent).toContain('Maria Oliveira');
    expect(checkinDate?.textContent).toContain('23/09/2025 09:15');
    expect(checkoutDate?.textContent).toContain('23/09/2025 21:30');
    expect(totalAmount?.textContent).toContain('R$ 450,00');
  });

  it('should call dialogRef.close(true) when the confirm button is clicked', () => {
    const confirmButton = fixture.debugElement.query(By.css('button[color="primary"]'));
    
    confirmButton.triggerEventHandler('click', null);

    expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
    expect(mockDialogRef.close).toHaveBeenCalledWith(true);
  });

  it('should call dialogRef.close(false) when the cancel button is clicked', () => {
    const cancelButton = fixture.debugElement.query(By.css('button:not([color="primary"])'));

    cancelButton.triggerEventHandler('click', null);

    expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
    expect(mockDialogRef.close).toHaveBeenCalledWith(false);
  });
});