import { Component, Inject, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { Guest } from '../../../../shared/models/guest.model';

@Component({
  selector: 'app-guest-form',
  standalone: true, 
  imports: [
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule
  ],
  templateUrl: './guest-form.html',
  styleUrl: './guest-form.scss'
})
export class GuestFormComponent {
  private fb = inject(FormBuilder);
  private dialogRef = inject(MatDialogRef<GuestFormComponent>);
  
  public data: Guest | null = inject(MAT_DIALOG_DATA, { optional: true });

  form = this.fb.group({
    name: [this.data?.name || '', Validators.required],
    document: [this.data?.document || '', Validators.required],
    phone: [this.data?.phone || ''],
  });

  get title(): string {
    return this.data ? 'Editar Hóspede' : 'Novo Hóspede';
  }

  onSave(): void {
    if (this.form.valid) {
      this.dialogRef.close(this.form.value);
    }
  }

  onCancel(): void {
    this.dialogRef.close();
  }
}