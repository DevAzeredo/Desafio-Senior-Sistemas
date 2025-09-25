import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { HarnessLoader } from '@angular/cdk/testing';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { MatButtonHarness } from '@angular/material/button/testing';
import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';

import { ReservationListComponent } from './reservation-list';
import { ArrayToDatePipe } from '../../../../shared/pipes/array-to-date-pipe';
import { Reservation, ReservationStatus } from '../../../../shared/models/reservation.model';

registerLocaleData(localePt);

const mockReservations: Reservation[] = [
  {
    id: 101,
    guests: [{ name: 'João da Silva', document: '111.222.333-44', phone: '555-0101' }],
    plannedCheckinDate: [2025, 9, 25, 14, 0],
    plannedCheckoutDate: [2025, 9, 27, 12, 0],
    plannedTotalAmount: 350.75,
    status: ReservationStatus.PENDING,
    withVehicle: true,
  }
];

describe('ReservationListComponent', () => {
  let component: ReservationListComponent;
  let fixture: ComponentFixture<ReservationListComponent>;
  let loader: HarnessLoader;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservationListComponent, ArrayToDatePipe, NoopAnimationsModule],
      providers: [{ provide: LOCALE_ID, useValue: 'pt-BR' }]
    }).compileComponents();

    fixture = TestBed.createComponent(ReservationListComponent);
    component = fixture.componentInstance;
    loader = TestbedHarnessEnvironment.loader(fixture);

    component.reservations = mockReservations;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display reservation data correctly in the table', () => {
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const guestNameCell = compiled.querySelector('td.mat-column-guestName');
    const checkInCell = compiled.querySelector('td.mat-column-checkInDate');
    const totalValueCell = compiled.querySelector('td.mat-column-totalValue');

    expect(guestNameCell?.textContent).toContain('João da Silva');
    expect(checkInCell?.textContent).toContain('25/09/2025 14:00');
    expect(totalValueCell?.textContent).toContain('R$ 350,75');
  });

  describe('when status is PENDING', () => {
    beforeEach(() => {
      component.status = 'PENDING';
      fixture.detectChanges();
    });

    it('should display check-in and cancel buttons', async () => {
      const buttons = await loader.getAllHarnesses(MatButtonHarness);
      expect(buttons.length).toBe(2);

      const checkinButtonText = await buttons[0].getText();
      const cancelButtonText = await buttons[1].getText();

      expect(checkinButtonText).toContain('Check-in');
      expect(cancelButtonText).toContain('Cancelar');
    });

    it('should emit onCheckin with reservation ID when check-in button is clicked', () => {
      spyOn(component.onCheckin, 'emit');

      const checkinButton = fixture.debugElement.query(By.css('button[color="primary"]'));
      checkinButton.triggerEventHandler('click', null);

      expect(component.onCheckin.emit).toHaveBeenCalledTimes(1);
      expect(component.onCheckin.emit).toHaveBeenCalledWith(mockReservations[0].id);
    });

    it('should emit onCancel with reservation ID when cancel button is clicked', () => {
      spyOn(component.onCancel, 'emit');

      const cancelButton = fixture.debugElement.query(By.css('button[color="warn"]'));
      cancelButton.triggerEventHandler('click', null);

      expect(component.onCancel.emit).toHaveBeenCalledTimes(1);
      expect(component.onCancel.emit).toHaveBeenCalledWith(mockReservations[0].id);
    });
  });

  describe('when status is ACTIVE', () => {
    beforeEach(() => {
      component.status = 'ACTIVE';
      fixture.detectChanges();
    });

    it('should display only the check-out button', async () => {
      const buttons = await loader.getAllHarnesses(MatButtonHarness);
      expect(buttons.length).toBe(1);

      const checkoutButtonText = await buttons[0].getText();
      expect(checkoutButtonText).toContain('Check-out');
    });

    it('should emit onCheckout with reservation ID when check-out button is clicked', () => {
      spyOn(component.onCheckout, 'emit');

      const checkoutButton = fixture.debugElement.query(By.css('button[color="accent"]'));
      checkoutButton.triggerEventHandler('click', null);

      expect(component.onCheckout.emit).toHaveBeenCalledTimes(1);
      expect(component.onCheckout.emit).toHaveBeenCalledWith(mockReservations[0].id);
    });
  });

  describe('when status is COMPLETED or CANCELLED', () => {
    it('should NOT display the actions column for COMPLETED status', () => {
      component.status = 'COMPLETED';
      fixture.detectChanges();

      const compiled = fixture.nativeElement as HTMLElement;
      const actionsHeader = compiled.querySelector('.mat-column-actions');

      expect(component.displayedColumns).not.toContain('actions');
      expect(actionsHeader).toBeFalsy();
    });

    it('should NOT display the actions column for CANCELLED status', () => {
      component.status = 'CANCELLED';
      fixture.detectChanges();

      const compiled = fixture.nativeElement as HTMLElement;
      const actionsHeader = compiled.querySelector('.mat-column-actions');

      expect(component.displayedColumns).not.toContain('actions');
      expect(actionsHeader).toBeFalsy();
    });
  });
});