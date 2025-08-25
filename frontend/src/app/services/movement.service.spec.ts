import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { MovementService } from './movement.service';
import { Movement } from '../models/models';

describe('MovementService', () => {
  let service: MovementService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [MovementService]
    });
    service = TestBed.inject(MovementService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should create a movement', () => {
    const accountNumber = '123456';
    const amount = 500;
    const testDate = new Date('2025-08-24T00:00:00Z');
    const mockResponse: Movement = {
      id: 1,
      date: testDate,
      type: 'CREDIT',
      amount: 500,
      balance: 1500,
      accountNumber: '123456'
    };

    service.createMovement(accountNumber, amount).subscribe(movement => {
      expect(movement).toEqual(mockResponse);
    });

    const req = httpMock.expectOne('/api/movements');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({accountNumber, amount});
    expect(req.request.method).toBe('POST');
    req.flush(mockResponse);
  });

  it('should get movements', () => {
    const accountNumber = '123456';
    const startDate = new Date('2025-08-01T00:00:00Z');
    const endDate = new Date('2025-08-24T23:59:59Z');
    const testDate = new Date('2025-08-24T12:00:00Z');
    const mockMovements: Movement[] = [{
      id: 1,
      date: testDate,
      type: 'CREDIT',
      amount: 500,
      balance: 1500,
      accountNumber: '123456'
    }];

    service.getMovements(accountNumber, startDate, endDate).subscribe(movements => {
      expect(movements).toEqual(mockMovements);
    });

    const formatDate = (date: Date) => date.toISOString().split('.')[0] + 'Z';
    const expectedUrl = `/api/movements?accountNumber=${accountNumber}&startDate=${formatDate(startDate)}&endDate=${formatDate(endDate)}`;
    const req = httpMock.expectOne(expectedUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockMovements);
  });

  it('should generate report', () => {
    const accountNumber = '123456';
    const startDate = new Date('2025-08-01T00:00:00Z');
    const endDate = new Date('2025-08-24T23:59:59Z');
    const mockBlob = new Blob(['test'], { type: 'application/pdf' });

    service.generateReport(accountNumber, startDate, endDate).subscribe(response => {
      expect(response).toEqual(mockBlob);
    });

    const formatDate = (date: Date) => date.toISOString().split('.')[0] + 'Z';
    const expectedUrl = `/api/movements/report?accountNumber=${accountNumber}&startDate=${formatDate(startDate)}&endDate=${formatDate(endDate)}`;
    const req = httpMock.expectOne(expectedUrl);
    expect(req.request.method).toBe('GET');
    req.flush(mockBlob);
  });

  it('should throw error for invalid amount', () => {
    expect(() => service.createMovement('123456', NaN)).toThrowError('Amount must be a valid number');
  });
});
