import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { CustomerService } from '../../core/api.service';
import { Customer } from '../../core/models';
import { getErrorMessage } from '../../core/error.util';

@Component({
  selector: 'app-customers',
  imports: [FormsModule, DatePipe],
  templateUrl: './customers.html'
})
export class Customers implements OnInit {
  private customerService = inject(CustomerService);

  customers = signal<Customer[]>([]);
  search = '';
  form: Customer = this.emptyForm();
  editingId: number | null = null;
  showForm = signal(false);
  error = signal('');
  message = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.customerService.getAll(this.search).subscribe({
      next: data => this.customers.set(data),
      error: err => this.error.set(getErrorMessage(err))
    });
  }

  newCustomer(): void {
    this.form = this.emptyForm();
    this.editingId = null;
    this.error.set('');
    this.showForm.set(true);
  }

  edit(c: Customer): void {
    this.form = { ...c };
    this.editingId = c.id!;
    this.error.set('');
    this.showForm.set(true);
  }

  cancel(): void {
    this.showForm.set(false);
  }

  save(): void {
    this.error.set('');
    if (!this.form.fullName || !this.form.address || !this.form.birthDate || !this.form.phone) {
      this.error.set('Todos los campos son obligatorios');
      return;
    }
    if (!/^\d{10}$/.test(this.form.phone)) {
      this.error.set('El telefono debe tener 10 digitos');
      return;
    }

    const request = this.editingId
      ? this.customerService.update(this.editingId, this.form)
      : this.customerService.create(this.form);

    request.subscribe({
      next: () => {
        this.message.set(this.editingId ? 'Cliente actualizado' : 'Cliente registrado');
        this.showForm.set(false);
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  remove(c: Customer): void {
    if (!confirm(`¿Eliminar al cliente ${c.fullName}?`)) {
      return;
    }
    this.customerService.delete(c.id!).subscribe({
      next: () => {
        this.message.set('Cliente eliminado');
        this.load();
      },
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }

  private emptyForm(): Customer {
    return { fullName: '', address: '', birthDate: '', phone: '' };
  }
}
