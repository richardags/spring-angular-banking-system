import { Component, OnInit } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { Movement } from '../models/models';
import { MovementService } from '../services/movement.service';
import { ActivatedRoute } from '@angular/router';

@Component({
    selector: 'app-movement-list',
    standalone: true,
    imports: [CommonModule, FormsModule, RouterModule],
    template: `
        <div class="container mt-4">
            <h2>Movements</h2>
            <div class="card mb-3">
                <div class="card-body">
                    <h3>Create Movement</h3>
                    <form (ngSubmit)="createMovement()" #movementForm="ngForm">
                        <div class="form-group">
                            <label>Amount</label>
                            <input type="number" 
                                   [(ngModel)]="amount" 
                                   name="amount" 
                                   class="form-control" 
                                   required
                                   #amountInput="ngModel"
                                   step="0.01">
                            <small class="form-text">Use negative numbers for withdrawals</small>
                            <div *ngIf="amountInput.invalid && (amountInput.dirty || amountInput.touched)" class="error-message">
                                <div *ngIf="amountInput.errors?.['required']">Amount is required</div>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-success" [disabled]="movementForm.invalid">Create</button>
                        </div>
                    </form>
                </div>
            </div>
            
            <div class="card mb-3">
                <div class="card-body">
                    <h3>Filter Movements</h3>
                    <form (ngSubmit)="loadMovements()">
                        <div class="row">
                            <div class="col">
                                <div class="form-group">
                                    <label>Start Date</label>
                                    <input type="date" [(ngModel)]="startDate" name="startDate" class="form-control">
                                </div>
                            </div>
                            <div class="col">
                                <div class="form-group">
                                    <label>Start Time</label>
                                    <input type="time" [(ngModel)]="startTime" name="startTime" class="form-control" value="00:00:00">
                                </div>
                            </div>
                        </div>
                        <div class="row mt-3">
                            <div class="col">
                                <div class="form-group">
                                    <label>End Date</label>
                                    <input type="date" [(ngModel)]="endDate" name="endDate" class="form-control">
                                </div>
                            </div>
                            <div class="col">
                                <div class="form-group">
                                    <label>End Time</label>
                                    <input type="time" [(ngModel)]="endTime" name="endTime" class="form-control" value="23:59:59">
                                </div>
                            </div>
                        </div>
                        <div class="form-actions">
                            <button type="submit" class="btn btn-primary me-2">Filter</button>
                            <button type="button" class="btn btn-secondary" (click)="generateReport()">Generate Report</button>
                        </div>
                    </form>
                </div>
            </div>
            
            <table class="table">
                <thead>
                    <tr>
                        <th>Date</th>
                        <th>Type</th>
                        <th>Amount</th>
                        <th>Balance</th>
                    </tr>
                </thead>
                <tbody>
                    <tr *ngFor="let movement of movements">
                        <td>{{movement.date | date:'medium'}}</td>
                        <td>{{movement.type}}</td>
                        <td>{{movement.amount}}</td>
                        <td>{{movement.balance}}</td>
                    </tr>
                </tbody>
            </table>
        </div>
    `
})
export class MovementListComponent implements OnInit {
    movements: Movement[] = [];
    amount = 0;
    startDate: string;
    endDate: string;
    startTime: string = '00:00:00';
    endTime: string = '23:59:59';
    accountNumber: string;
    
    constructor(
        private movementService: MovementService,
        private route: ActivatedRoute
    ) {
        this.accountNumber = this.route.snapshot.params['accountNumber'];
        const today = new Date();
        const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1);
        const lastDayOfMonth = new Date(today.getFullYear(), today.getMonth() + 1, 0);
        this.startDate = firstDayOfMonth.toISOString().split('T')[0];
        this.endDate = lastDayOfMonth.toISOString().split('T')[0];
    }
    
    ngOnInit() {
        this.loadMovements();
    }
    
    private getDateWithTime(date: string, time: string): Date {
        try {
            // Handle missing time by using defaults
            const [inputHours = 0, inputMinutes = 0, inputSeconds = 0] = (time || '00:00:00').split(':').map(Number);
            const [year, month, day] = date.split('-').map(Number);
            
            // Create date directly in UTC to avoid timezone issues
            return new Date(Date.UTC(year, month - 1, day, inputHours, inputMinutes, inputSeconds));
        } catch (error) {
            console.error('Error creating date:', error);
            throw new Error('Invalid date or time format');
        }
    }

    loadMovements() {
        try {
            const startDateTime = this.getDateWithTime(this.startDate, this.startTime);
            const endDateTime = this.getDateWithTime(this.endDate, this.endTime);
        
        this.movementService.getMovements(
            this.accountNumber,
            startDateTime,
            endDateTime
        ).subscribe(movements => this.movements = movements);
        } catch (error) {
            console.error('Error loading movements:', error);
        }
    }
    
    createMovement() {
        this.movementService.createMovement(this.accountNumber, this.amount)
            .subscribe(() => {
                this.loadMovements();
                this.amount = 0;
            });
    }
    
    generateReport() {
        try {
            const startDateTime = this.getDateWithTime(this.startDate, this.startTime);
            const endDateTime = this.getDateWithTime(this.endDate, this.endTime);
            
            this.movementService.generateReport(
                this.accountNumber,
                startDateTime,
                endDateTime
            ).subscribe(blob => {
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = url;
                a.download = `movements-report-${this.accountNumber}-${this.startDate}-${this.endDate}.pdf`;
                document.body.appendChild(a);
                a.click();
                window.URL.revokeObjectURL(url);
                a.remove();
            });
        } catch (error) {
            console.error('Error generating report:', error);
        }
    }
}
