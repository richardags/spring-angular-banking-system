import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AccountService } from './account.service';
import { Account } from '../models/models';

describe('AccountService', () => {
  let service: AccountService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AccountService]
    });
    service = TestBed.inject(AccountService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should get all accounts', () => {
    const mockAccounts: Account[] = [
      { accountNumber: '123', accountType: 'SAVINGS', initialBalance: 1000, currentBalance: 1000, status: true, clientId: 1 }
    ];

    service.getAccounts().subscribe(accounts => {
      expect(accounts).toEqual(mockAccounts);
    });

    const req = httpMock.expectOne('/api/accounts');
    expect(req.request.method).toBe('GET');
    req.flush(mockAccounts);
  });

  it('should get account by number', () => {
    const mockAccount: Account = {
      accountNumber: '123',
      accountType: 'SAVINGS',
      initialBalance: 1000,
      currentBalance: 1000,
      status: true,
      clientId: 1
    };

    service.getAccount('123').subscribe(account => {
      expect(account).toEqual(mockAccount);
    });

    const req = httpMock.expectOne('/api/accounts/123');
    expect(req.request.method).toBe('GET');
    req.flush(mockAccount);
  });

  it('should get accounts by client id', () => {
    const mockAccounts: Account[] = [
      { accountNumber: '123', accountType: 'SAVINGS', initialBalance: 1000, currentBalance: 1000, status: true, clientId: 1 }
    ];

    service.getAccountsByClient(1).subscribe(accounts => {
      expect(accounts).toEqual(mockAccounts);
    });

    const req = httpMock.expectOne('/api/accounts/client/1');
    expect(req.request.method).toBe('GET');
    req.flush(mockAccounts);
  });

  it('should create an account', () => {
    const mockAccount: Account = {
      accountNumber: '123',
      accountType: 'SAVINGS',
      initialBalance: 1000,
      currentBalance: 1000,
      status: true,
      clientId: 1
    };

    service.createAccount(mockAccount).subscribe(account => {
      expect(account).toEqual(mockAccount);
    });

    const req = httpMock.expectOne(req => 
      req.method === 'POST' && 
      req.url.endsWith('/api/accounts')
    );
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      accountNumber: mockAccount.accountNumber,
      accountType: mockAccount.accountType,
      initialBalance: mockAccount.initialBalance,
      clientId: mockAccount.clientId
    });
    req.flush(mockAccount);
  });

  it('should update account status', () => {
    const mockAccount: Account = {
      accountNumber: '123',
      accountType: 'SAVINGS',
      initialBalance: 1000,
      currentBalance: 1000,
      status: false,
      clientId: 1
    };

    service.updateStatus('123', false).subscribe(response => {
      expect(response).toEqual(mockAccount);
    });

    const req = httpMock.expectOne(req => 
      req.method === 'PATCH' && 
      req.url.endsWith('/api/accounts/123/status')
    );
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ status: false });
    req.flush(mockAccount);
  });
});
