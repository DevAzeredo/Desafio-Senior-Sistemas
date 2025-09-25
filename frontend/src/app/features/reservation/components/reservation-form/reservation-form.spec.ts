import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { ReactiveFormsModule } from '@angular/forms';
import { MatDialogRef } from '@angular/material/dialog';
import { of, throwError } from 'rxjs';

import { ReservationFormComponent } from './reservation-form';
import { GuestService } from '../../../guest/services/guest';
import { Guest } from '../../../../shared/models/guest.model';

const mockDialogRef = {
  close: jasmine.createSpy('close'),
};

const mockGuestService = {
  findGuests: jasmine.createSpy('findGuests').and.returnValue(of([])),
};

const mockGuests: Guest[] = [
  { id: 1, name: 'Ana Beatriz', document: '111', phone: '123' },
  { id: 2, name: 'Carlos Daniel', document: '222', phone: '456' },
];

describe('ReservationFormComponent', () => {
  let component: ReservationFormComponent;
  let fixture: ComponentFixture<ReservationFormComponent>;

  beforeEach(async () => {
    mockDialogRef.close.calls.reset();
    mockGuestService.findGuests.calls.reset();

    await TestBed.configureTestingModule({
      imports: [
        ReservationFormComponent,
        NoopAnimationsModule,
        ReactiveFormsModule,
      ],
      providers: [
        { provide: MatDialogRef, useValue: mockDialogRef },
        { provide: GuestService, useValue: mockGuestService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ReservationFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Form Validation', () => {
    it('should be invalid when created', () => {
      expect(component.form.valid).toBeFalse();
    });

    it('should be invalid if dates are missing', () => {
      component.form.controls.guestIds.setValue([1]);
      expect(component.form.valid).toBeFalse();
    });

    it('should be valid when all required fields are filled', () => {
      const today = new Date();
      const tomorrow = new Date(today);
      tomorrow.setDate(today.getDate() + 2);

      component.form.controls.plannedCheckinDate.setValue(new Date());
      component.form.controls.plannedCheckoutDate.setValue(tomorrow);
      component.form.controls.guestIds.setValue([123]);

      expect(component.form.valid).toBeTrue();
    });
  });

  it('should clear checkout date if checkin date is set after it', () => {
    const checkinDate = new Date('2025-10-20');
    const checkoutDate = new Date('2025-10-22');
    component.form.controls.plannedCheckinDate.setValue(checkinDate);
    component.form.controls.plannedCheckoutDate.setValue(checkoutDate);

    expect(component.form.controls.plannedCheckoutDate.value).toEqual(
      checkoutDate
    );

    const newCheckinDate = new Date('2025-10-25');
    component.form.controls.plannedCheckinDate.setValue(newCheckinDate);
    fixture.detectChanges();

    expect(component.form.controls.plannedCheckoutDate.value).toBeNull();
  });

  describe('Guest Search', () => {
    it('should call guestService.findGuests on search and update results', () => {
      mockGuestService.findGuests.and.returnValue(of(mockGuests));
      component.searchCriteria.set('name');
      component.searchValue.set('Ana');

      component.onSearch();

      expect(component.isLoadingSearch()).toBeFalse();
      expect(mockGuestService.findGuests).toHaveBeenCalledWith('name', 'Ana');
      expect(component.searchResults()).toEqual(mockGuests);
    });

    it('should filter out already selected guests from search results', () => {
      component.selectedGuests.set([mockGuests[0]]);
      mockGuestService.findGuests.and.returnValue(of(mockGuests));
      component.searchValue.set('a');

      component.onSearch();

      expect(component.searchResults().length).toBe(1);
      expect(component.searchResults()[0]).toEqual(mockGuests[1]);
    });

    it('should handle error from guestService gracefully', () => {
      mockGuestService.findGuests.and.returnValue(
        throwError(() => new Error('API Error'))
      );
      component.searchValue.set('Error');

      component.onSearch();

      expect(component.isLoadingSearch()).toBeFalse();
      expect(component.searchResults()).toEqual([]);
    });
  });

  describe('Guest Management', () => {
    it('should add a guest to selectedGuests and update form control', () => {
      component.searchResults.set([...mockGuests]);

      component.addGuest(mockGuests[0]);

      expect(component.selectedGuests().length).toBe(1);
      expect(component.selectedGuests()[0].name).toBe('Ana Beatriz');
      expect(component.searchResults().length).toBe(1);
      expect(component.form.controls.guestIds.value).toEqual([1]);
    });

    it('should remove a guest from selectedGuests and update form control', () => {
      component.selectedGuests.set([mockGuests[0]]);
      component.form.controls.guestIds.setValue([1]);

      component.removeGuest(mockGuests[0]);

      expect(component.selectedGuests().length).toBe(0);
      expect(component.form.controls.guestIds.value).toEqual([]);
    });
  });

  describe('Dialog Actions', () => {
    it('should not close dialog on save if form is invalid', () => {
      component.onSave();
      expect(mockDialogRef.close).not.toHaveBeenCalled();
    });

    it('should close dialog with formatted payload on save when form is valid', () => {
      const today = new Date();
      const checkinDate = new Date(today);
      checkinDate.setDate(today.getDate() + 1);

      const checkoutDate = new Date(checkinDate);
      checkoutDate.setDate(checkinDate.getDate() + 2);

      component.form.patchValue({
        plannedCheckinDate: checkinDate,
        plannedCheckoutDate: checkoutDate,
        withVehicle: true,
        guestIds: [1],
      });

      component.onSave();

      const expectedCheckin = `${checkinDate.getFullYear()}-${(
        checkinDate.getMonth() + 1
      )
        .toString()
        .padStart(2, '0')}-${checkinDate
        .getDate()
        .toString()
        .padStart(2, '0')}T14:00:00`;
      const expectedCheckout = `${checkoutDate.getFullYear()}-${(
        checkoutDate.getMonth() + 1
      )
        .toString()
        .padStart(2, '0')}-${checkoutDate
        .getDate()
        .toString()
        .padStart(2, '0')}T12:00:00`;

      expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
      expect(mockDialogRef.close).toHaveBeenCalledWith({
        plannedCheckinDate: expectedCheckin,
        plannedCheckoutDate: expectedCheckout,
        withVehicle: true,
        guestIds: [1],
      });
    });

    it('should close dialog without payload on cancel', () => {
      component.onCancel();
      expect(mockDialogRef.close).toHaveBeenCalledTimes(1);
      expect(mockDialogRef.close).toHaveBeenCalledWith();
    });
  });
});
