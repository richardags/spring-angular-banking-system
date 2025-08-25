import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Client } from '../models/models';

@Injectable({
    providedIn: 'root'
})
export class ClientService {
    private apiUrl = '/api/clients';
    
    constructor(private http: HttpClient) {}
    
    getClients(): Observable<Client[]> {
        return this.http.get<Client[]>(this.apiUrl);
    }
    
    getClient(id: number): Observable<Client> {
        return this.http.get<Client>(`${this.apiUrl}/${id}`);
    }
    
    createClient(client: Client): Observable<Client> {
        return this.http.post<Client>(this.apiUrl, client);
    }
    
    updateClient(id: number, client: Client): Observable<Client> {
        return this.http.put<Client>(`${this.apiUrl}/${id}`, client);
    }
    
    deleteClient(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${id}`);
    }
    
    updateStatus(id: number, status: boolean): Observable<Client> {
        return this.http.patch<Client>(`${this.apiUrl}/${id}/status`, { status });
    }
}
