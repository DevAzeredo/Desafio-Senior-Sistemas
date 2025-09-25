import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HarnessLoader } from '@angular/cdk/testing';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { MatTableHarness } from '@angular/material/table/testing';
import { MatButtonHarness } from '@angular/material/button/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { GuestListComponent } from './guest-list';
import { Guest } from '../../../../shared/models/guest.model';

describe('GuestListComponent', () => {
  let component: GuestListComponent;
  let fixture: ComponentFixture<GuestListComponent>;
  let loader: HarnessLoader;

  const mockGuests: Guest[] = [
    { id: 1, name: 'João da Silva', document: '123.456.789-00', phone: '(11) 98765-4321' },
    { id: 2, name: 'Maria Oliveira', document: '987.654.321-99', phone: '(21) 91234-5678' },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GuestListComponent, NoopAnimationsModule],
    }).compileComponents();

    fixture = TestBed.createComponent(GuestListComponent);
    component = fixture.componentInstance;
    loader = TestbedHarnessEnvironment.loader(fixture);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the empty state when guests array is empty', () => {
    component.guests = [];
    fixture.detectChanges();

    const emptyStateElement = fixture.nativeElement.querySelector('.empty-state p');
    expect(emptyStateElement).toBeTruthy();
    expect(emptyStateElement.textContent).toContain('Nenhum hóspede encontrado.');

    const tableElement = fixture.nativeElement.querySelector('table');
    expect(tableElement).toBeFalsy();
  });

  it('should display the table with guest data when guests are provided', async () => {
    component.guests = mockGuests;
    fixture.detectChanges();

    const tableHarness = await loader.getHarness(MatTableHarness);
    const rows = await tableHarness.getRows();

    expect(rows.length).toBe(2);

    const firstRowCells = await rows[0].getCells();
    const firstRowCellsText = await Promise.all(
      firstRowCells.map(cell => cell.getText())
    );

    expect(firstRowCellsText).toEqual([
      'João da Silva',
      '123.456.789-00',
      '(11) 98765-4321',
    ]);

    const emptyStateElement = fixture.nativeElement.querySelector('.empty-state');
    expect(emptyStateElement).toBeFalsy();
  });

});