import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { VehicleService } from '../../core/api.service';
import { Category, Vehicle, VehicleStatus } from '../../core/models';
import { getErrorMessage } from '../../core/error.util';

@Component({
  selector: 'app-vehicles',
  imports: [FormsModule, CurrencyPipe],
  templateUrl: './vehicles.html'
})
export class Vehicles implements OnInit {
  private vehicleService = inject(VehicleService);

  vehicles = signal<Vehicle[]>([]);
  categories = signal<Category[]>([]);
  form: Vehicle = this.emptyForm();
  editingId: number | null = null;
  showForm = signal(false);
  error = signal('');
  message = signal('');

  // para el cambio de estado
  statusVehicle = signal<Vehicle | null>(null);
  newStatus: VehicleStatus = 'DISPONIBLE';
  statusNotes = '';

  ngOnInit(): void {
    this.load();
    this.vehicleService.getCategories().subscribe(data => this.categories.set(data));
  }

  load(): void {
    this.vehicleService.getAll().subscribe({
      next: data => this.vehicles.set(data),
      error: err => this.error.set(getErrorMessage(err))
    });
  }

  newVehicle(): void {
    this.form = this.emptyForm();
    this.editingId = null;
    this.error.set('');
    this.statusVehicle.set(null);
    this.showForm.set(true);
  }

  edit(v: Vehicle): void {
    this.form = { ...v };
    this.editingId = v.id!;
    this.error.set('');
    this.statusVehicle.set(null);
    this.showForm.set(true);
  }

  // cuando cambian la categoria ponemos su tarifa como sugerencia
  onCategoryChange(): void {
    const cat = this.categories().find(c => c.id === Number(this.form.categoryId));
    if (cat && !this.editingId) {
      this.form.dailyRate = cat.dailyRate;
    }
  }

  save(): void {
    this.error.set('');
    const f = this.form;
    if (!f.plate || !f.brand || !f.model || !f.year || !f.seats || !f.transmission || !f.categoryId) {
      this.error.set('Faltan campos obligatorios');
      return;
    }
    f.categoryId = Number(f.categoryId);

    const request = this.editingId
      ? this.vehicleService.update(this.editingId, f)
      : this.vehicleService.create(f);

    request.subscribe({
      next: () => {
        this.message.set(this.editingId ? 'Vehículo actualizado' : 'Vehículo registrado');
        this.showForm.set(false);
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  openStatus(v: Vehicle): void {
    this.showForm.set(false);
    this.error.set('');
    this.statusVehicle.set(v);
    this.newStatus = v.status === 'MANTENIMIENTO' ? 'DISPONIBLE' : 'MANTENIMIENTO';
    this.statusNotes = v.conditionNotes ?? '';
  }

  saveStatus(): void {
    const v = this.statusVehicle();
    if (!v) return;
    this.vehicleService.changeStatus(v.id!, this.newStatus, this.statusNotes).subscribe({
      next: () => {
        this.message.set('Estado actualizado');
        this.statusVehicle.set(null);
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  remove(v: Vehicle): void {
    if (!confirm(`¿Eliminar el vehículo ${v.plate}?`)) return;
    this.vehicleService.delete(v.id!).subscribe({
      next: () => {
        this.message.set('Vehículo eliminado');
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  private emptyForm(): Vehicle {
    return {
      plate: '', brand: '', model: '', year: null, color: '', seats: 5,
      transmission: 'AUTOMATICA', dailyRate: null, conditionNotes: '', categoryId: null
    };
  }
}
