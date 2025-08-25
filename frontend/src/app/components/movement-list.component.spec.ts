/// <reference types="jasmine" />
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MovementListComponent } from './movement-list.component';
import { MovementService } from '../services/movement.service';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { of } from 'rxjs';
import { Movement } from '../models/models';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

describe('MovementListComponent', () => {
  let component: MovementListComponent;
  let fixture: ComponentFixture<MovementListComponent>;
  let movementService: MovementService;

  const mockMovements: Movement[] = [
    {
      id: 1,
      date: new Date('2025-08-24T12:00:00Z'),
      type: 'CREDIT',
      amount: 1000,
      balance: 1000,
      accountNumber: '123456'
    }
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        CommonModule,
        FormsModule,
        RouterModule.forRoot([]),
        MovementListComponent
      ],
      providers: [
        MovementService,
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: { params: { accountNumber: '123456' } }
          }
        }
      ]
    }).compileComponents();

    movementService = TestBed.inject(MovementService);
    spyOn(movementService, 'getMovements').and.returnValue(of(mockMovements));

    fixture = TestBed.createComponent(MovementListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load movements on init', () => {
    const today = new Date('2025-08-24T12:00:00Z');  // Use the fixed date
    const firstDayOfMonth = new Date('2025-08-01T00:00:00Z'); // August 1, 2025
    const lastDayOfMonth = new Date('2025-08-31T23:59:59Z'); // August 31, 2025 23:59:59
    
    expect(movementService.getMovements).toHaveBeenCalledWith(
      '123456',
      jasmine.any(Date),
      jasmine.any(Date)
    );
    expect(component.movements).toEqual(mockMovements);
  });

  it('should create movement', () => {
    spyOn(movementService, 'createMovement').and.returnValue(of(mockMovements[0]));
    spyOn(component, 'loadMovements');

    component.amount = 1000;
    component.createMovement();

    expect(movementService.createMovement).toHaveBeenCalledWith('123456', 1000);
    expect(component.loadMovements).toHaveBeenCalled();
    expect(component.amount).toBe(0);
  });

  it('should generate report', () => {
    const mockBlob = new Blob(['test'], { type: 'application/pdf' });
    spyOn(movementService, 'generateReport').and.returnValue(of(mockBlob));
    
    const createObjectURLSpy = jasmine.createSpy('createObjectURL').and.returnValue('blob:test');
    const revokeObjectURLSpy = jasmine.createSpy('revokeObjectURL');
    
    spyOn(URL, 'createObjectURL').and.callFake(createObjectURLSpy);
    spyOn(URL, 'revokeObjectURL').and.callFake(revokeObjectURLSpy);

    const mockAnchor = document.createElement('a');
    spyOn(mockAnchor, 'click');
    spyOn(document, 'createElement').and.returnValue(mockAnchor);
    spyOn(document.body, 'appendChild');
    spyOn(document.body, 'removeChild');
    jasmine.clock().mockDate(new Date('2025-07-31T21:00:00-03:00'));

    // Set up the component's date range
    component.startDate = '2025-07-31';
    component.endDate = '2025-08-31';

    // Call generate report
    component.generateReport();

    expect(movementService.generateReport).toHaveBeenCalledWith(
      '123456',
      jasmine.any(Date),
      jasmine.any(Date)
    );
    expect(URL.createObjectURL).toHaveBeenCalledWith(mockBlob);
    expect(document.createElement).toHaveBeenCalledWith('a');
    expect(mockAnchor.href).toBe('blob:test');
    expect(mockAnchor.download).toMatch(/movements-report-123456-.*\.pdf/);
    expect(document.body.appendChild).toHaveBeenCalledWith(mockAnchor);
    expect(mockAnchor.click).toHaveBeenCalled();
    expect(URL.revokeObjectURL).toHaveBeenCalledWith('blob:test');
  });
});
