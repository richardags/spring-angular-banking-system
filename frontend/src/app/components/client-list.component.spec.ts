/// <reference types="jasmine" />
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ClientListComponent } from './client-list.component';
import { ClientService } from '../services/client.service';
import { of } from 'rxjs';
import { Client } from '../models/models';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterModule } from '@angular/router';

describe('ClientListComponent', () => {
  let component: ClientListComponent;
  let fixture: ComponentFixture<ClientListComponent>;
  let clientService: ClientService;

  const mockClients: Client[] = [
    {
      id: 1,
      name: 'John Doe',
      gender: 'M',
      age: 30,
      identification: '123456789',
      address: '123 Main St',
      phone: '1234567890',
      password: 'password123',
      status: true
    }
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterModule.forRoot([]), ClientListComponent],
      providers: [ClientService]
    }).compileComponents();

    clientService = TestBed.inject(ClientService);
    spyOn(clientService, 'getClients').and.returnValue(of(mockClients));

    fixture = TestBed.createComponent(ClientListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load clients on init', () => {
    expect(clientService.getClients).toHaveBeenCalled();
    expect(component.clients).toEqual(mockClients);
  });

  it('should delete client', () => {
    spyOn(clientService, 'deleteClient').and.returnValue(of(void 0));
    spyOn(component, 'loadClients');

    component.deleteClient(1);

    expect(clientService.deleteClient).toHaveBeenCalledWith(1);
    expect(component.loadClients).toHaveBeenCalled();
  });

  it('should toggle client status', () => {
    const updatedClient = { ...mockClients[0], status: false };
    spyOn(clientService, 'updateStatus').and.returnValue(of(updatedClient));
    spyOn(component, 'loadClients');
    spyOn(window, 'confirm').and.returnValue(true);

    component.toggleStatus(mockClients[0]);

    expect(clientService.updateStatus).toHaveBeenCalledWith(1, false);
    expect(component.loadClients).toHaveBeenCalled();
  });
});
