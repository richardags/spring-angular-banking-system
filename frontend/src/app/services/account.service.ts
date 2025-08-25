import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Account } from '../models/models';

@Injectable({
    providedIn: 'root'
})
export class AccountService {
    private apiUrl = '/api/accounts';
    
    constructor(private http: HttpClient) {}
    
    getAccounts(): Observable<Account[]> {
        return this.http.get<Account[]>(this.apiUrl);
    }
    
    getAccount(accountNumber: string): Observable<Account> {
        return this.http.get<Account>(`${this.apiUrl}/${accountNumber}`);
    }
    
    getAccountsByClient(clientId: number): Observable<Account[]> {
        return this.http.get<Account[]>(`${this.apiUrl}/client/${clientId}`);
    }
    
    createAccount(account: Account): Observable<Account> {
        const payload = {
            accountNumber: account.accountNumber,
            accountType: account.accountType,
            initialBalance: account.initialBalance,
            clientId: account.clientId
        };
        return this.http.post<Account>(this.apiUrl, payload);
    }
    
    updateStatus(accountNumber: string, status: boolean): Observable<Account> {
        return this.http.patch<Account>(`${this.apiUrl}/${accountNumber}/status`, { status });
    }
}
