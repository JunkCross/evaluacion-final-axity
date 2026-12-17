import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';
import { getErrorMessage } from '../../core/error.util';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  employeeNumber = '';
  password = '';
  error = signal('');
  loading = signal(false);

  onSubmit(): void {
    if (!this.employeeNumber || !this.password) {
      this.error.set('Ingresa tu numero de empleado y contraseña');
      return;
    }
    this.loading.set(true);
    this.error.set('');
    this.auth.login(this.employeeNumber, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/rentas']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        this.error.set(getErrorMessage(err));
      }
    });
  }
}
