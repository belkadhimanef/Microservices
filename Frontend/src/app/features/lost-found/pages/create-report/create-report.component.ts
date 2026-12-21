import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { SignalementService } from '../../services/signalement.service';
import { CreateSignalementRequest } from '../../models/signalement.models';

@Component({
  selector: 'app-create-report',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './create-report.component.html',
  styleUrl: './create-report.component.css',
})
export class CreateReportComponent {
  private fb     = inject(FormBuilder);
  private svc    = inject(SignalementService);
  private router = inject(Router);

  loading   = signal(false);
  error     = signal('');
  success   = signal(false);

  // Files selected for upload (uploaded after report creation)
  selectedFiles: File[] = [];
  uploadingPhotos = signal(false);

  form = this.fb.group({
    nomAnimal:   ['', Validators.required],
    espece:      ['', Validators.required],
    description: [''],
    type:        ['LOST' as 'LOST' | 'FOUND', Validators.required],
    contact:     [''],
    adresse:     ['', Validators.required],
    latitude:    [null as number | null],
    longitude:   [null as number | null],
  });

  get f() { return this.form.controls; }

  onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      this.selectedFiles = Array.from(input.files).slice(0, 5);
    }
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.loading.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    const payload: CreateSignalementRequest = {
      nomAnimal:   v.nomAnimal!,
      espece:      v.espece!,
      description: v.description ?? '',
      type:        v.type as 'LOST' | 'FOUND',
      contact:     v.contact ?? '',
      localisation: {
        adresse:   v.adresse!,
        latitude:  v.latitude ?? null,
        longitude: v.longitude ?? null,
      },
    };

    this.svc.create(payload).subscribe({
      next: (created) => {
        if (this.selectedFiles.length > 0) {
          this.uploadPhotos(created.id);
        } else {
          this.router.navigate(['/lost-found', created.id]);
        }
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.error?.message ?? 'Could not create report. Please try again.');
      },
    });
  }

  private uploadPhotos(reportId: number): void {
    this.uploadingPhotos.set(true);
    let done = 0;
    for (const file of this.selectedFiles) {
      this.svc.uploadPhoto(reportId, file).subscribe({
        next: () => { done++; if (done === this.selectedFiles.length) this.router.navigate(['/lost-found', reportId]); },
        error: () => { done++; if (done === this.selectedFiles.length) this.router.navigate(['/lost-found', reportId]); },
      });
    }
  }
}
