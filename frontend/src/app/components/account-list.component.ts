import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Account } from '../models/models';
import { AccountService } from '../services/account.service';
import { ActivatedRoute } from '@angular/router';

@Component({
    selector: 'app-account-list',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule],
    template: `
        <div class="container mt-4">
            <h2>Accounts</h2>
            <button class="btn btn-primary mb-3" (click)="showCreateForm = true">
                Create Account
            </button>
            
            <div *ngIf="showCreateForm" class="card mb-3">
                <div class="card-body">
                    <h3>Create Account</h3>
                    <form (ngSubmit)="createAccount()">
                        <div class="form-group">
                            <label>Account Number</label>
                            <input [(ngModel)]="newAccount.accountNumber" name="accountNumber" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Type</label>
                            <select [(ngModel)]="newAccount.accountType" name="accountType" class="form-control">
                                <option value="SAVINGS">Savings</option>
                                <option value="CHECKING">Checking</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Initial Balance</label>
                            <input type="number" [(ngModel)]="newAccount.initialBalance" name="initialBalance" class="form-control">
                        </div>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-success">Create</button>
                            <button type="button" class="btn btn-secondary ml-2" (click)="showCreateForm = false">Cancel</button>
                        </div>
                    </form>
                </div>
            </div>
            
            <table class="table">
                <thead>
                    <tr>
                        <th>Account Number</th>
                        <th>Type</th>
                        <th>Balance</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <tr *ngFor="let account of accounts">
                        <td>{{account.accountNumber}}</td>
                        <td>{{account.accountType}}</td>
                        <td>{{account.initialBalance}}</td>
                        <td>{{account.status ? 'Active' : 'Inactive'}}</td>
                        <td class="actions">
                            <button class="btn btn-sm btn-primary me-2" [routerLink]="['/accounts', account.accountNumber, 'movements']">View Movements</button>
                            <button class="btn btn-sm me-2" [class.btn-success]="!account.status" [class.btn-warning]="account.status"
                                    (click)="toggleStatus(account)">
                                {{account.status ? 'Deactivate' : 'Activate'}}
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    `
})
export class AccountListComponent implements OnInit {
    accounts: Account[] = [];
    showCreateForm = false;
    clientId: number;
    newAccount: Account = {
        accountNumber: '',
        accountType: '',
        initialBalance: 0,
        status: true,
        clientId: 0
    };
    
    constructor(
        private accountService: AccountService,
        private route: ActivatedRoute
    ) {
        this.clientId = +this.route.snapshot.params['clientId'];
    }
    
    ngOnInit() {
        this.loadAccounts();
    }
    
    loadAccounts() {
        if (this.clientId) {
            this.accountService.getAccountsByClient(this.clientId)
                .subscribe((accounts: Account[]) => this.accounts = accounts);
        } else {
            this.accountService.getAccounts()
                .subscribe((accounts: Account[]) => this.accounts = accounts);
        }
    }
    
    createAccount() {
        if (this.clientId) {
            this.newAccount.clientId = this.clientId;
        }
        this.accountService.createAccount(this.newAccount)
            .subscribe(() => {
                this.loadAccounts();
                this.showCreateForm = false;
                this.newAccount = {
                    accountNumber: '',
                    accountType: '',
                    initialBalance: 0,
                    status: true,
                    clientId: 0
                };
            });
    }
    
    toggleStatus(account: Account) {
        const newStatus = !account.status;
        const action = newStatus ? 'activate' : 'deactivate';
        
        if (confirm(`Are you sure you want to ${action} this account?`)) {
            this.accountService.updateStatus(account.accountNumber, newStatus)
                .subscribe(() => {
                    account.status = newStatus;
                    this.loadAccounts();
                });
        }
    }
}
