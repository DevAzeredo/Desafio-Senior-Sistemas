import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, FormControl, ReactiveFormsModule, Validators } from '@angular/forms';

import { MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatSelectModule } from '@angular/material/select';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatChipsModule } from '@angular/material/chips';

import { Guest } from '../../../../shared/models/guest.model';
import { GuestService, SearchCriteria } from '../../../guest/services/guest';

@Component({
  selector: 'app-reservation-form',
  standalone: true,
  imports: [
    ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule,
    MatButtonModule, MatDatepickerModule, MatNativeDateModule, MatCheckboxModule,
    MatSelectModule, MatListModule, MatIconModule, MatProgressSpinnerModule,
    MatChipsModule, MatNativeDateModule
  ],
  templateUrl: './reservation-form.html',
  styleUrl: './reservation-form.scss'
})
export class ReservationFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<ReservationFormComponent>);
  private guestService = inject(GuestService);
  protected today = new Date();

  searchCriteria = signal<SearchCriteria>('name');
  searchValue = signal<string>('');
  isLoadingSearch = signal<boolean>(false);
  searchResults = signal<Guest[]>([]);
  selectedGuests = signal<Guest[]>([]);

  form = this.fb.group({
    plannedCheckinDate: [null as Date | null, Validators.required],
    plannedCheckoutDate: [null as Date | null, Validators.required],
    withVehicle: [false, Validators.required],
    guestIds: new FormControl<number[]>([], Validators.minLength(1)),
  });
  ngOnInit(): void {
    this.setupDateValidation();
  }

  private setupDateValidation(): void {
    const checkinControl = this.form.controls.plannedCheckinDate;
    const checkoutControl = this.form.controls.plannedCheckoutDate;

    checkinControl.valueChanges.subscribe(checkinDate => {
      const checkoutDate = checkoutControl.value;

      if (checkinDate && checkoutDate && checkoutDate <= checkinDate) {
        checkoutControl.setValue(null);
      }
    });
  }

  get title(): string {
    return 'Nova Reserva';
  }

  onSearch(): void {
    const value = this.searchValue();
    if (!value) {
      this.searchResults.set([]);
      return;
    }

    this.isLoadingSearch.set(true);
    this.guestService.findGuests(this.searchCriteria(), value).subscribe({
      next: (guests) => {
        const selectedIds = this.selectedGuests().map(g => g.id);
        const filteredGuests = guests.filter(g => !selectedIds.includes(g.id));
        this.searchResults.set(filteredGuests);
        this.isLoadingSearch.set(false);
      },
      error: () => {
        this.searchResults.set([]);
        this.isLoadingSearch.set(false);
      }
    });
  }

  addGuest(guest: Guest): void {
    this.selectedGuests.update(guests => [...guests, guest]);
    this.searchResults.update(guests => guests.filter(g => g.id !== guest.id));
    this.updateGuestIdsControl();
  }

  removeGuest(guestToRemove: Guest): void {
    this.selectedGuests.update(guests => guests.filter(g => g.id !== guestToRemove.id));
    this.updateGuestIdsControl();
  }

  private updateGuestIdsControl(): void {
    const ids = this.selectedGuests().map(g => g.id as number);
    this.form.controls.guestIds.setValue(ids);
  }
  
  private formatDateToBackend(date: Date, time: string): string {
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    return `${year}-${month}-${day}T${time}`;
  }

  onSave(): void {
    if (this.form.valid) {
      const formValue = this.form.getRawValue();

      const payload = {
        ...formValue,
        plannedCheckinDate: this.formatDateToBackend(formValue.plannedCheckinDate!, '14:00:00'),
        plannedCheckoutDate: this.formatDateToBackend(formValue.plannedCheckoutDate!, '12:00:00'),
      };

      this.dialogRef.close(payload);
    }
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}