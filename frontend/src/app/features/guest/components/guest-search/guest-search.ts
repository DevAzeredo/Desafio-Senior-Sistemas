import { Component, EventEmitter, Output, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { SearchCriteria } from '../../services/guest'

export interface SearchEvent {
  criteria: SearchCriteria;
  value: string;
}

@Component({
  selector: 'app-guest-search',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './guest-search.html',
  styleUrl: './guest-search.scss'
})
export class GuestSearchComponent {
  private fb = inject(FormBuilder);

  @Output() search = new EventEmitter<SearchEvent>();

  searchForm = this.fb.group({
    criteria: ['name' as SearchCriteria, Validators.required],
    value: ['', Validators.required],
  });

  onSubmit(): void {
    if (this.searchForm.valid && this.searchForm.value.value) {
      // Emite o evento com os dados do formulário
      this.search.emit(this.searchForm.value as SearchEvent);
    }
  }
}