import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { UserService } from '../../core/services/user.service';
import { UserResponse } from '../../core/models/user.models';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css',
})
export class ProfileComponent implements OnInit {
  private fb          = inject(FormBuilder);
  private userService = inject(UserService);

  user       = signal<UserResponse | null>(null);
  loadError  = signal('');
  saveMsg    = signal('');
  saveError  = signal('');
  saving     = signal(false);
  photoUrl   = signal<string | null>(null);

  form = this.fb.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName:  ['', [Validators.required, Validators.maxLength(100)]],
    phone:     ['', Validators.maxLength(30)],
    address:   ['', Validators.maxLength(255)],
  });

  get firstName() { return this.form.controls.firstName; }
  get lastName()  { return this.form.controls.lastName; }
  get phone()     { return this.form.controls.phone; }
  get address()   { return this.form.controls.address; }

  ngOnInit(): void {
    this.photoUrl.set(this.userService.getPhoto());

    this.userService.getMyProfile().subscribe({
      next: (u) => {
        this.user.set(u);
        this.form.patchValue({
          firstName: u.firstName,
          lastName:  u.lastName,
          phone:     u.phone ?? '',
          address:   u.address ?? '',
        });
      },
      error: () => this.loadError.set('Failed to load profile. Please refresh the page.'),
    });
  }

  // ── Profile update ───────────────────────────────────────────────────────

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.saveMsg.set('');
    this.saveError.set('');

    const { firstName, lastName, phone, address } = this.form.getRawValue();
    const payload = {
      firstName: firstName ?? undefined,
      lastName:  lastName ?? undefined,
      phone:     phone    || undefined,
      address:   address  || undefined,
    };

    this.userService.updateMyProfile(payload).subscribe({
      next: (updated) => {
        this.user.set(updated);
        this.saving.set(false);
        this.saveMsg.set('Profile updated successfully.');
        setTimeout(() => this.saveMsg.set(''), 3500);
      },
      error: (err) => {
        this.saving.set(false);
        this.saveError.set(
          err?.error?.message ?? 'Failed to update profile. Please try again.',
        );
      },
    });
  }

  // ── Photo handling ───────────────────────────────────────────────────────

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file  = input.files?.[0];
    if (!file) return;

    // Only allow images under 5 MB
    if (!file.type.startsWith('image/')) {
      this.saveError.set('Please select an image file.');
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      this.saveError.set('Image must be smaller than 5 MB.');
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = reader.result as string;
      this.userService.savePhoto(dataUrl);
      this.photoUrl.set(dataUrl);
      this.saveError.set('');
    };
    reader.readAsDataURL(file);

    // Reset input so the same file can be re-selected if removed and added again
    input.value = '';
  }

  removePhoto(): void {
    this.userService.removePhoto();
    this.photoUrl.set(null);
  }

  // ── Helpers ──────────────────────────────────────────────────────────────

  get roleLabel(): string {
    const map: Record<string, string> = {
      USER:         'Pet Owner',
      SHELTER:      'Shelter',
      VETERINARIAN: 'Veterinarian',
      ADMIN:        'Administrator',
    };
    return map[this.user()?.role ?? ''] ?? (this.user()?.role ?? '');
  }

  formatDate(raw: string | undefined): string {
    if (!raw) return '—';
    return new Date(raw).toLocaleDateString('en-US', {
      year: 'numeric', month: 'long', day: 'numeric',
    });
  }
}
