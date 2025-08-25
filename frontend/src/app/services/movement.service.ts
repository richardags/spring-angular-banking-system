import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Movement } from '../models/models';

@Injectable({
    providedIn: 'root'
})
export class MovementService {
    private apiUrl = '/api/movements';
    
    constructor(private http: HttpClient) {}
    
    createMovement(accountNumber: string, amount: number): Observable<Movement> {
        // Ensure amount is a valid number
        if (amount === null || amount === undefined || isNaN(amount)) {
            throw new Error('Amount must be a valid number');
        }
        return this.http.post<Movement>(
            `${this.apiUrl}`, { accountNumber, amount });
    }
    
    private formatDate(date: Date): string {
        try {
            if (!(date instanceof Date) || isNaN(date.getTime())) {
                throw new Error('Invalid date');
            }
            // Format the date manually to avoid potential issues with toISOString
            const pad = (num: number) => num.toString().padStart(2, '0');
            
            return `${date.getUTCFullYear()}-${pad(date.getUTCMonth() + 1)}-${pad(date.getUTCDate())}` +
                   `T${pad(date.getUTCHours())}:${pad(date.getUTCMinutes())}:${pad(date.getUTCSeconds())}Z`;
        } catch (error) {
            console.error('Error formatting date:', error);
            throw error;
        }
    }
    
    getMovements(accountNumber: string, startDate: Date, endDate: Date): Observable<Movement[]> {
        return this.http.get<Movement[]>(
            `${this.apiUrl}?accountNumber=${accountNumber}&startDate=${this.formatDate(startDate)}&endDate=${this.formatDate(endDate)}`);
    }
    
    generateReport(accountNumber: string, startDate: Date, endDate: Date): Observable<Blob> {
        const headers = new HttpHeaders({ Accept: 'application/pdf' });
        return this.http.get(
            `${this.apiUrl}/report?accountNumber=${accountNumber}&startDate=${this.formatDate(startDate)}&endDate=${this.formatDate(endDate)}`,
            { headers, responseType: 'blob' }
        );
    }
}
