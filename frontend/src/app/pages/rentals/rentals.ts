import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { CustomerService, RentalService, VehicleService } from '../../core/api.service';
import { Customer, Rental, Vehicle, VehicleStatus } from '../../core/models';
import { getErrorMessage } from '../../core/error.util';

// fecha de hoy en formato yyyy-MM-dd (hora local)
function today(): string {
  const d = new Date();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${month}-${day}`;
}

function daysBetween(start: string, end: string): number {
  const ms = new Date(end).getTime() - new Date(start).getTime();
  const days = Math.round(ms / (1000 * 60 * 60 * 24));
  return Math.max(days, 1);
}

@Component({
  selector: 'app-rentals',
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './rentals.html'
})
export class Rentals implements OnInit {
  private rentalService = inject(RentalService);
  private vehicleService = inject(VehicleService);
  private customerService = inject(CustomerService);

  rentals = signal<Rental[]>([]);
  statusFilter = 'ACTIVA';
  error = signal('');
  message = signal('');

  // nueva renta
  showNew = signal(false);
  customers = signal<Customer[]>([]);
  availableVehicles = signal<Vehicle[]>([]);
  selectedVehicleId = signal<number | null>(null);
  newRental = { customerId: null as number | null, startDate: today(), endDate: today(), startNotes: '' };

  selectedVehicle = computed(() =>
    this.availableVehicles().find(v => v.id === this.selectedVehicleId()) ?? null
  );

  // devolucion
  returning = signal<Rental | null>(null);
  returnForm = { returnDate: today(), vehicleStatus: 'DISPONIBLE' as VehicleStatus, conditionNotes: '', returnNotes: '' };

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.rentalService.getAll(this.statusFilter).subscribe({
      next: data => this.rentals.set(data),
      error: err => this.error.set(getErrorMessage(err))
    });
  }

  openNew(): void {
    this.error.set('');
    this.returning.set(null);
    this.newRental = { customerId: null, startDate: today(), endDate: today(), startNotes: '' };
    this.selectedVehicleId.set(null);
    this.customerService.getAll().subscribe(data => this.customers.set(data));
    this.vehicleService.getAvailable().subscribe(data => this.availableVehicles.set(data));
    this.showNew.set(true);
  }

  estimatedTotal(): number {
    const v = this.selectedVehicle();
    if (!v || !this.newRental.startDate || !this.newRental.endDate) return 0;
    if (this.newRental.endDate < this.newRental.startDate) return 0;
    return daysBetween(this.newRental.startDate, this.newRental.endDate) * (v.dailyRate ?? 0);
  }

  saveRental(): void {
    this.error.set('');
    const vehicleId = this.selectedVehicleId();
    if (!this.newRental.customerId || !vehicleId) {
      this.error.set('Selecciona cliente y vehículo');
      return;
    }
    if (this.newRental.endDate < this.newRental.startDate) {
      this.error.set('La fecha de fin no puede ser menor a la de inicio');
      return;
    }

    this.rentalService.create({
      customerId: Number(this.newRental.customerId),
      vehicleId: vehicleId,
      startDate: this.newRental.startDate,
      endDate: this.newRental.endDate,
      startNotes: this.newRental.startNotes
    }).subscribe({
      next: r => {
        this.message.set(`Renta #${r.id} registrada. Total estimado: $${r.estimatedTotal}`);
        this.showNew.set(false);
        this.statusFilter = 'ACTIVA';
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  openReturn(r: Rental): void {
    this.error.set('');
    this.showNew.set(false);
    this.returnForm = { returnDate: today(), vehicleStatus: 'DISPONIBLE', conditionNotes: '', returnNotes: '' };
    this.returning.set(r);
  }

  finalTotal(): number {
    const r = this.returning();
    if (!r || !this.returnForm.returnDate) return 0;
    return daysBetween(r.startDate, this.returnForm.returnDate) * r.dailyRate;
  }

  saveReturn(): void {
    const r = this.returning();
    if (!r) return;
    this.error.set('');
    this.rentalService.registerReturn(r.id, this.returnForm).subscribe({
      next: res => {
        this.message.set(`Devolución registrada. Total final: $${res.finalTotal}. Vehículo ${res.plate} quedó ${this.returnForm.vehicleStatus}`);
        this.returning.set(null);
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }
}
