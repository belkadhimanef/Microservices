import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

// Must match the backend RegisterRequest password constraint exactly.
const PASSWORD_PATTERN =
  /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&_#^])[A-Za-z\d@$!%*?&_#^]{8,}$/;

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css',
})
export class RegisterComponent {
  private fb     = inject(FormBuilder);
  private auth   = inject(AuthService);
  private router = inject(Router);

  form = this.fb.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName:  ['', [Validators.required, Validators.maxLength(100)]],
    email:     ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    password:  ['', [Validators.required, Validators.pattern(PASSWORD_PATTERN)]],
    role:      ['USER' as 'USER' | 'SHELTER' | 'VETERINARIAN', Validators.required],
    phone:     ['', Validators.maxLength(30)],
    address:   ['', Validators.maxLength(255)],
  });

  loading      = false;
  errorMsg     = '';
  showPassword = false;

  get firstName() { return this.form.controls.firstName; }
  get lastName()  { return this.form.controls.lastName; }
  get email()     { return this.form.controls.email; }
  get password()  { return this.form.controls.password; }
  get role()      { return this.form.controls.role; }
  get phone()     { return this.form.controls.phone; }
  get address()   { return this.form.controls.address; }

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

    // Strip empty optional fields — backend accepts null/undefined fine,
    // but it's cleaner to send only what's filled in.
    const { firstName, lastName, email, password, role, phone, address } = this.form.getRawValue();
    const payload = {
      firstName: firstName!,
      lastName:  lastName!,
      email:     email!,
      password:  password!,
      role:      role! as 'USER' | 'SHELTER' | 'VETERINARIAN',
      ...(phone   ? { phone }   : {}),
      ...(address ? { address } : {}),
    };

    this.auth.register(payload).subscribe({
      next: () => this.router.navigate(['/profile']),
      error: (err) => {
        this.loading  = false;
        this.errorMsg = this.parseError(err);
      },
    });
  }

  private parseError(err: any): string {
    const status = err?.status;
    if (status === 409) return 'An account with this email already exists.';
    if (status === 400) {
      // Backend returns fieldErrors map for validation failures
      const fieldErrors: Record<string, string> = err?.error?.fieldErrors ?? {};
      const first = Object.values(fieldErrors)[0];
      return first ?? (err?.error?.message ?? 'Please check your inputs.');
    }
    if (err?.error?.message) return err.error.message;
    return 'Something went wrong. Please try again.';
  }
}
