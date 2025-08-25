/// <reference types="jasmine" />
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AccountListComponent } from './account-list.component';
import { AccountService } from '../services/account.service';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { of } from 'rxjs';
import { Account } from '../models/models';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

describe('AccountListComponent', () => {
  let component: AccountListComponent;
  let fixture: ComponentFixture<AccountListComponent>;
  let accountService: AccountService;
  let mockActivatedRoute: any;

  const mockAccounts: Account[] = [
    {
      accountNumber: '123456',
      accountType: 'SAVINGS',
      initialBalance: 1000,
      currentBalance: 1000,
      status: true,
      clientId: 1
    }
  ];

  beforeEach(async () => {
    mockActivatedRoute = {
      params: of({ clientId: '1' })
    };

    await TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, CommonModule, FormsModule, RouterModule.forRoot([]), AccountListComponent],
      providers: [
        AccountService,
        { 
          provide: ActivatedRoute, 
          useValue: { 
            snapshot: { params: { clientId: '1' } }
          }
        }
      ]
    }).compileComponents();

    accountService = TestBed.inject(AccountService);
    spyOn(accountService, 'getAccountsByClient').and.returnValue(of(mockAccounts));

    fixture = TestBed.createComponent(AccountListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load accounts on init', () => {
    expect(accountService.getAccountsByClient).toHaveBeenCalledWith(1);
    expect(component.accounts).toEqual(mockAccounts);
  });

  it('should create account', () => {
    const newAccount: Account = {
      accountNumber: '654321',
      accountType: 'SAVINGS',
      initialBalance: 2000,
      status: true,
      clientId: 1
    };

    spyOn(accountService, 'createAccount').and.returnValue(of(newAccount));
    spyOn(component, 'loadAccounts');

    component.newAccount = newAccount;
    component.createAccount();

    expect(accountService.createAccount).toHaveBeenCalledWith(newAccount);
    expect(component.loadAccounts).toHaveBeenCalled();
    expect(component.showCreateForm).toBeFalse();
  });

  it('should toggle account status', () => {
    const mockAccount = { ...mockAccounts[0], status: false };
    spyOn(window, 'confirm').and.returnValue(true);
    spyOn(accountService, 'updateStatus').and.returnValue(of(mockAccount));
    spyOn(component, 'loadAccounts');

    component.toggleStatus(mockAccounts[0]);

    expect(accountService.updateStatus).toHaveBeenCalledWith('123456', false);
    expect(component.loadAccounts).toHaveBeenCalled();
  });
});
