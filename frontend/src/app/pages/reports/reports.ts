import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ReportService } from '../../core/api.service';
import { AvailabilityReport, RentalReport } from '../../core/models';
import { getErrorMessage } from '../../core/error.util';

@Component({
  selector: 'app-reports',
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './reports.html',
  styleUrl: './reports.css'
})
export class Reports implements OnInit {
  private reportService = inject(ReportService);

  tab = signal<'realizadas' | 'activas' | 'disponibilidad'>('realizadas');
  from = '';
  to = '';
  rentalReport = signal<RentalReport | null>(null);
  activeReport = signal<RentalReport | null>(null);
  availability = signal<AvailabilityReport | null>(null);
  error = signal('');

  ngOnInit(): void {
    const now = new Date();
    this.from = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-01`;
    this.to = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
    this.loadRentals();
    this.reportService.activeRentals().subscribe(r => this.activeReport.set(r));
    this.reportService.availability().subscribe(r => this.availability.set(r));
  }

  loadRentals(): void {
    this.error.set('');
    this.reportService.rentals(this.from, this.to).subscribe({
      next: r => this.rentalReport.set(r),
      error: (err: HttpErrorResponse) => this.error.set(getErrorMessage(err))
    });
  }
}
