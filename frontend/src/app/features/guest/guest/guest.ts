import { Component, OnInit, inject, signal, effect } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { GuestService } from '../services/guest'; 
import { Guest } from '../../../shared/models/guest.model';
import { GuestFormComponent } from '../components/guest-form/guest-form';
import { Observable } from 'rxjs';

import { MatTabsModule } from '@angular/material/tabs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { GuestListComponent } from '../components/guest-list/guest-list';
import { AsyncPipe } from '@angular/common';

import { GuestSearchComponent, SearchEvent } from '../components/guest-search/guest-search';



@Component({
  selector: 'app-guest',
  standalone: true,
  imports: [
    MatTabsModule,
    MatButtonModule,
    MatIconModule,
    GuestListComponent,
    GuestSearchComponent,
    AsyncPipe
  ],
  templateUrl: './guest.html',
  styleUrl: './guest.scss'
})

export class GuestComponent implements OnInit {
  private guestService = inject(GuestService);
  private dialog = inject(MatDialog);

  searchResults = signal<Guest[]>([]);
  isLoadingSearch = signal<boolean>(false);

  protected checkedInGuests$!: Observable<Guest[]>;
  protected pendingCheckInGuests$!: Observable<Guest[]>;
  
  ngOnInit(): void {
    this.loadData();
  }

  private loadData(): void {
    this.checkedInGuests$ = this.guestService.getCheckedInGuests();
    this.pendingCheckInGuests$ = this.guestService.getPendingCheckInGuests();
  }
  
  handleSearch(event: SearchEvent): void {
    if (!event.value) {
      this.searchResults.set([]);
      return;
    }
    
    this.isLoadingSearch.set(true);
    this.guestService.findGuests(event.criteria, event.value).subscribe({
      next: (guests) => {
        this.searchResults.set(Array.isArray(guests) ? guests : [guests]);
        this.isLoadingSearch.set(false);
      },
      error: () => {
        this.searchResults.set([]); 
        this.isLoadingSearch.set(false);
      }
    });
  }
  
  openGuestForm(): void {
    const dialogRef = this.dialog.open(GuestFormComponent, {
      width: '450px',
      height:'450px',
      disableClose: true 
    });

    dialogRef.afterClosed().subscribe((result: Omit<Guest, 'id'> | undefined) => {
      if (result) {
        this.guestService.createGuest(result).subscribe({
          next: () => {
            console.log('Hóspede criado com sucesso!');
            this.loadData(); 
          },
          error: (err) => console.error('Erro ao criar hóspede:', err)
        });
      }
    });
  }
  
}