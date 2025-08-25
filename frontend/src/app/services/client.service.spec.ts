import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ClientService } from './client.service';
import { Client } from '../models/models';

describe('ClientService', () => {
  let service: ClientService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ClientService]
    });
    service = TestBed.inject(ClientService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should get all clients', () => {
    const mockClients: Client[] = [
      { id: 1, name: 'John', gender: 'M', age: 30, identification: '123', address: 'Address 1', phone: '1234567890', password: 'pass123', status: true }
    ];

    service.getClients().subscribe(clients => {
      expect(clients).toEqual(mockClients);
    });

    const req = httpMock.expectOne('/api/clients');
    expect(req.request.method).toBe('GET');
    req.flush(mockClients);
  });

  it('should create a client', () => {
    const mockClient: Client = {
      id: 1,
      name: 'John',
      gender: 'M',
      age: 30,
      identification: '123',
      address: 'Address 1',
      phone: '1234567890',
      password: 'pass123',
      status: true
    };

    service.createClient(mockClient).subscribe(client => {
      expect(client).toEqual(mockClient);
    });

    const req = httpMock.expectOne(req => 
      req.method === 'POST' && 
      req.url.endsWith('/api/clients')
    );
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(mockClient);
    req.flush(mockClient);
  });

  it('should update a client', () => {
    const mockClient: Client = {
      id: 1,
      name: 'John Updated',
      gender: 'M',
      age: 31,
      identification: '123',
      address: 'Address 1',
      phone: '1234567890',
      password: 'pass123',
      status: true
    };

    service.updateClient(1, mockClient).subscribe(client => {
      expect(client).toEqual(mockClient);
    });

    const req = httpMock.expectOne(req => 
      req.method === 'PUT' && 
      req.url.endsWith('/api/clients/1')
    );
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(mockClient);
    req.flush(mockClient);
  });

  it('should delete a client', () => {
    service.deleteClient(1).subscribe(response => {
      expect(response).toBeNull();
    });

    const req = httpMock.expectOne(req => 
      req.method === 'DELETE' && 
      req.url.endsWith('/api/clients/1')
    );
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
