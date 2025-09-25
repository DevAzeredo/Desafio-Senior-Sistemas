import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { MatDialog, MatDialogRef } from '@angular/material/dialog';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { GuestComponent } from './guest';
import { GuestService } from '../services/guest';
import { Guest } from '../../../shared/models/guest.model';
import { SearchEvent } from '../components/guest-search/guest-search';

describe('GuestComponent', () => {
  let component: GuestComponent;
  let fixture: ComponentFixture<GuestComponent>;
  let guestServiceSpy: jasmine.SpyObj<GuestService>;
  let dialogSpy: jasmine.SpyObj<MatDialog>;

  beforeEach(async () => {
    guestServiceSpy = jasmine.createSpyObj('GuestService', [
      'getCheckedInGuests',
      'getPendingCheckInGuests',
      'findGuests',
      'createGuest'
    ]);
    dialogSpy = jasmine.createSpyObj('MatDialog', ['open']);

    guestServiceSpy.getCheckedInGuests.and.returnValue(of([]));
    guestServiceSpy.getPendingCheckInGuests.and.returnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [
        GuestComponent,
        NoopAnimationsModule
      ],
      providers: [
        { provide: GuestService, useValue: guestServiceSpy },
        { provide: MatDialog, useValue: dialogSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(GuestComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load initial data on ngOnInit', () => {
    expect(guestServiceSpy.getCheckedInGuests).toHaveBeenCalledTimes(1);
    expect(guestServiceSpy.getPendingCheckInGuests).toHaveBeenCalledTimes(1);
  });

  describe('handleSearch', () => {
    it('should call findGuests service when search value is provided', () => {
      const searchEvent: SearchEvent = { criteria: 'name', value: 'Ana' };
      const mockResult: Guest[] = [{ id: 1, name: 'Ana', document: '123', phone: '456' }];
      guestServiceSpy.findGuests.and.returnValue(of(mockResult));

      component.handleSearch(searchEvent);

      expect(guestServiceSpy.findGuests).toHaveBeenCalledWith(searchEvent.criteria, searchEvent.value);
      expect(component.searchResults()).toEqual(mockResult);
      expect(component.isLoadingSearch()).toBeFalse();
    });

    it('should reset search results if value is empty', () => {
      component.handleSearch({ criteria: 'name', value: '' } as SearchEvent);
      expect(guestServiceSpy.findGuests).not.toHaveBeenCalled();
      expect(component.searchResults()).toEqual([]);
    });
  });

  describe('openGuestForm', () => {
    it('should open the dialog', () => {
      dialogSpy.open.and.returnValue({ afterClosed: () => of(undefined) } as MatDialogRef<any>);
      component.openGuestForm();
      expect(dialogSpy.open).toHaveBeenCalledTimes(1);
    });

    it('should call createGuest service if dialog returns data', () => {
      const newGuestData: Omit<Guest, 'id'> = { name: 'Carlos', document: '789', phone: '101' };
      dialogSpy.open.and.returnValue({ afterClosed: () => of(newGuestData) } as MatDialogRef<any>);
      guestServiceSpy.createGuest.and.returnValue(of({ id: 2, ...newGuestData }));

      component.openGuestForm();

      expect(guestServiceSpy.createGuest).toHaveBeenCalledWith(newGuestData);
      expect(guestServiceSpy.getCheckedInGuests).toHaveBeenCalledTimes(2);
    });

    it('should NOT call createGuest service if dialog is cancelled', () => {
      dialogSpy.open.and.returnValue({ afterClosed: () => of(undefined) } as MatDialogRef<any>);
      
      component.openGuestForm();

      expect(guestServiceSpy.createGuest).not.toHaveBeenCalled();
    });
  });
});