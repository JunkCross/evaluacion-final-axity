import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_URL } from './api.config';
import { AvailabilityReport, Category, Customer, Rental, RentalReport, Vehicle, VehicleStatus } from './models';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private url = `${API_URL}/customers`;

  getAll(search = ''): Observable<Customer[]> {
    const params = search ? new HttpParams().set('search', search) : undefined;
    return this.http.get<Customer[]>(this.url, { params });
  }

  create(c: Customer): Observable<Customer> {
    return this.http.post<Customer>(this.url, c);
  }

  update(id: number, c: Customer): Observable<Customer> {
    return this.http.put<Customer>(`${this.url}/${id}`, c);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class VehicleService {
  private http = inject(HttpClient);
  private url = `${API_URL}/vehicles`;

  getAll(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(this.url);
  }

  getAvailable(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.url}/available`);
  }

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${API_URL}/categories`);
  }

  create(v: Vehicle): Observable<Vehicle> {
    return this.http.post<Vehicle>(this.url, v);
  }

  update(id: number, v: Vehicle): Observable<Vehicle> {
    return this.http.put<Vehicle>(`${this.url}/${id}`, v);
  }

  changeStatus(id: number, status: VehicleStatus, conditionNotes: string): Observable<Vehicle> {
    return this.http.patch<Vehicle>(`${this.url}/${id}/status`, { status, conditionNotes });
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class RentalService {
  private http = inject(HttpClient);
  private url = `${API_URL}/rentals`;

  getAll(status = ''): Observable<Rental[]> {
    const params = status ? new HttpParams().set('status', status) : undefined;
    return this.http.get<Rental[]>(this.url, { params });
  }

  create(data: { customerId: number; vehicleId: number; startDate: string; endDate: string; startNotes: string }): Observable<Rental> {
    return this.http.post<Rental>(this.url, data);
  }

  registerReturn(id: number, data: { returnDate: string; vehicleStatus: VehicleStatus; conditionNotes: string; returnNotes: string }): Observable<Rental> {
    return this.http.put<Rental>(`${this.url}/${id}/return`, data);
  }
}

@Injectable({ providedIn: 'root' })
export class ReportService {
  private http = inject(HttpClient);
  private url = `${API_URL}/reports`;

  rentals(from: string, to: string): Observable<RentalReport> {
    let params = new HttpParams();
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get<RentalReport>(`${this.url}/rentals`, { params });
  }

  activeRentals(): Observable<RentalReport> {
    return this.http.get<RentalReport>(`${this.url}/active-rentals`);
  }

  availability(): Observable<AvailabilityReport> {
    return this.http.get<AvailabilityReport>(`${this.url}/availability`);
  }
}
