import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { GuestFormComponent } from './guest-form';

describe('GuestFormComponent', () => {
  let component: GuestFormComponent;
  let fixture: ComponentFixture<GuestFormComponent>;
  let dialogRefSpy: jasmine.SpyObj<MatDialogRef<GuestFormComponent>>;

  async function setupComponent(data: any) {
    const spy = jasmine.createSpyObj('MatDialogRef', ['close']);

    await TestBed.configureTestingModule({
      imports: [
        GuestFormComponent,
        NoopAnimationsModule 
      ],
      providers: [
        { provide: MatDialogRef, useValue: spy },
        { provide: MAT_DIALOG_DATA, useValue: data }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(GuestFormComponent);
    component = fixture.componentInstance;
    dialogRefSpy = TestBed.inject(MatDialogRef) as jasmine.SpyObj<MatDialogRef<GuestFormComponent>>;
    fixture.detectChanges();
  }

  describe('in create mode', () => {
    beforeEach(async () => {
      await setupComponent(null);
    });

    it('should create', () => {
      expect(component).toBeTruthy();
    });

    it('should have the title "Novo Hóspede"', () => {
      expect(component.title).toBe('Novo Hóspede');
    });

    it('should not close the dialog if the form is invalid', () => {
      component.onSave();
      expect(dialogRefSpy.close).not.toHaveBeenCalled();
    });

    it('should close the dialog with form data on save when form is valid', () => {
      const guestData = { name: 'João', document: '123', phone: '456' };
      component.form.setValue(guestData);
      component.onSave();
      expect(dialogRefSpy.close).toHaveBeenCalledWith(guestData);
    });
  });

  describe('in edit mode', () => {
    const mockGuest = { id: 1, name: 'Ana', document: '111', phone: '222' };

    beforeEach(async () => {
      await setupComponent(mockGuest);
    });

    it('should have the title "Editar Hóspede"', () => {
      expect(component.title).toBe('Editar Hóspede');
    });

    it('should populate the form with existing guest data', () => {
      expect(component.form.value).toEqual({
        name: mockGuest.name,
        document: mockGuest.document,
        phone: mockGuest.phone
      });
    });
  });

  it('should close the dialog without data on cancel', async () => {
    await setupComponent(null);
    component.onCancel();
    expect(dialogRefSpy.close).toHaveBeenCalledWith(); 
  });
});