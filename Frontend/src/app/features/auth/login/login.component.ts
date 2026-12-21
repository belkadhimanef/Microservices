import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css',
})
export class LoginComponent {
  private fb      = inject(FormBuilder);
  private auth    = inject(AuthService);
  private router  = inject(Router);

  form = this.fb.group({
    email:    ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  loading    = false;
  errorMsg   = '';
  showPassword = false;

  get email()    { return this.form.controls.email; }
  get password() { return this.form.controls.password; }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading  = true;
    this.errorMsg = '';

    this.auth.login(this.form.getRawValue() as { email: string; password: string }).subscribe({
      next: () => this.router.navigate(['/profile']),
      error: (err) => {
        this.loading  = false;
        this.errorMsg = this.parseError(err);
      },
    });
  }

  private parseError(err: any): string {
    const status = err?.status;
    if (status === 401) return 'Invalid email or password.';
    if (status === 403) return 'Your account has been disabled. Please contact support.';
    if (err?.error?.message) return err.error.message;
    return 'Something went wrong. Please try again.';
  }
}
