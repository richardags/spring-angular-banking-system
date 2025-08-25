import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Client } from '../models/models';
import { ClientService } from '../services/client.service';

@Component({
    selector: 'app-client-list',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule],
    template: `
        <div class="container mt-4">
            <h2>Clients</h2>
            <button class="btn btn-primary mb-3" (click)="showCreateForm = true">
                Create Client
            </button>
            
            <div *ngIf="showCreateForm" class="card mb-3">
                <div class="card-body">
                    <h3>Create Client</h3>
                    <form (ngSubmit)="createClient()">
                        <div class="form-group">
                            <label>Name</label>
                            <input [(ngModel)]="newClient.name" name="name" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Gender</label>
                            <select [(ngModel)]="newClient.gender" name="gender" class="form-control">
                                <option value="M">Male</option>
                                <option value="F">Female</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label>Age</label>
                            <input type="number" [(ngModel)]="newClient.age" name="age" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Identification</label>
                            <input [(ngModel)]="newClient.identification" name="identification" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Address</label>
                            <input [(ngModel)]="newClient.address" name="address" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Phone</label>
                            <input [(ngModel)]="newClient.phone" name="phone" class="form-control">
                        </div>
                        <div class="form-group">
                            <label>Password</label>
                            <input type="password" [(ngModel)]="newClient.password" name="password" class="form-control">
                        </div>
                        <button type="submit" class="btn btn-success">Create</button>
                        <button type="button" class="btn btn-secondary ml-2" (click)="showCreateForm = false">Cancel</button>
                    </form>
                </div>
            </div>
            
            <table class="table">
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Gender</th>
                        <th>Age</th>
                        <th>Identification</th>
                        <th>Address</th>
                        <th>Phone</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <tr *ngFor="let client of clients">
                        <td>{{client.name}}</td>
                        <td>{{client.gender}}</td>
                        <td>{{client.age}}</td>
                        <td>{{client.identification}}</td>
                        <td>{{client.address}}</td>
                        <td>{{client.phone}}</td>
                        <td>{{client.status ? 'Active' : 'Inactive'}}</td>
                        <td>
                            <button class="btn btn-sm btn-primary me-2" [routerLink]="['/clients', client.id, 'accounts']" *ngIf="client.id">View Accounts</button>
                            <button class="btn btn-sm me-2" [class.btn-success]="!client.status" [class.btn-warning]="client.status"
                                    (click)="toggleStatus(client)" *ngIf="client.id">
                                {{client.status ? 'Deactivate' : 'Activate'}}
                            </button>
                        </td>
                    </tr>
                </tbody>
            </table>
        </div>
    `
})
export class ClientListComponent implements OnInit {
    clients: Client[] = [];
    showCreateForm = false;
    newClient: Client = {
        name: '',
        gender: '',
        age: 0,
        identification: '',
        address: '',
        phone: '',
        password: '',
        status: true
    };
    
    constructor(private clientService: ClientService) {}
    
    ngOnInit() {
        this.loadClients();
    }
    
    loadClients() {
        this.clientService.getClients()
            .subscribe((clients: Client[]) => this.clients = clients);
    }
    
    createClient() {
        this.clientService.createClient(this.newClient)
            .subscribe(() => {
                this.loadClients();
                this.showCreateForm = false;
                this.newClient = {
                    name: '',
                    gender: '',
                    age: 0,
                    identification: '',
                    address: '',
                    phone: '',
                    password: '',
                    status: true
                };
            });
    }
    
    deleteClient(id: number | undefined) {
        if (!id) return;
        if (confirm('Are you sure you want to delete this client?')) {
            this.clientService.deleteClient(id)
                .subscribe(() => this.loadClients());
        }
    }
    
    toggleStatus(client: Client) {
        if (!client.id) return;
        const newStatus = !client.status;
        const action = newStatus ? 'activate' : 'deactivate';
        
        if (confirm(`Are you sure you want to ${action} this client?`)) {
            this.clientService.updateStatus(client.id, newStatus)
                .subscribe(() => {
                    client.status = newStatus;
                    this.loadClients();
                });
        }
    }
}
