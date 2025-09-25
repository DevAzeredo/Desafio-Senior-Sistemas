import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { GuestSearchComponent, SearchEvent } from './guest-search';
import { SearchCriteria } from '../../services/guest';

describe('GuestSearchComponent', () => {
  let component: GuestSearchComponent;
  let fixture: ComponentFixture<GuestSearchComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GuestSearchComponent, ReactiveFormsModule, NoopAnimationsModule],
    }).compileComponents();

    fixture = TestBed.createComponent(GuestSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize the form with default values and be invalid', () => {
    const form = component.searchForm;
    expect(form.get('criteria')?.value).toBe('name');
    expect(form.get('value')?.value).toBe('');
    expect(form.invalid).toBeTrue();
  });

  it('should be valid when the value field is filled', () => {
    const form = component.searchForm;
    form.get('value')?.setValue('John Doe');
    expect(form.valid).toBeTrue();
  });

  it('should NOT emit search event if form is invalid on submit', () => {
    spyOn(component.search, 'emit');

    expect(component.searchForm.invalid).toBeTrue();

    component.onSubmit();

    expect(component.search.emit).not.toHaveBeenCalled();
  });

  it('should emit search event with form data when form is valid on submit', () => {
    spyOn(component.search, 'emit');

    const testData: SearchEvent = {
      criteria: 'document' as SearchCriteria,
      value: '123.456.789-00',
    };
    component.searchForm.setValue(testData);
    fixture.detectChanges(); 

    expect(component.searchForm.valid).toBeTrue();

    component.onSubmit();

    expect(component.search.emit).toHaveBeenCalled();
    expect(component.search.emit).toHaveBeenCalledWith(testData);
  });
});
