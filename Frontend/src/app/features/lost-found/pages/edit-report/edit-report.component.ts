import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SignalementService } from '../../services/signalement.service';
import { UpdateSignalementRequest } from '../../models/signalement.models';

@Component({
  selector: 'app-edit-report',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './edit-report.component.html',
  styleUrl: './edit-report.component.css',
})
export class EditReportComponent implements OnInit {
  private fb     = inject(FormBuilder);
  private svc    = inject(SignalementService);
  private router = inject(Router);
  private route  = inject(ActivatedRoute);

  reportId = 0;
  loading  = signal(true);
  saving   = signal(false);
  error    = signal('');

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

  ngOnInit(): void {
    this.reportId = Number(this.route.snapshot.paramMap.get('id'));
    this.svc.getById(this.reportId).subscribe({
      next: (r) => {
        this.form.patchValue({
          nomAnimal:   r.nomAnimal,
          espece:      r.espece,
          description: r.description,
          type:        r.type,
          contact:     r.contact,
          adresse:     r.localisation?.adresse ?? '',
          latitude:    r.localisation?.latitude ?? null,
          longitude:   r.localisation?.longitude ?? null,
        });
        this.loading.set(false);
      },
      error: () => { this.error.set('Report not found.'); this.loading.set(false); },
    });
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    const payload: UpdateSignalementRequest = {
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

    this.svc.update(this.reportId, payload).subscribe({
      next: () => this.router.navigate(['/lost-found', this.reportId]),
      error: (err) => {
        this.saving.set(false);
        this.error.set(err?.error?.message ?? 'Could not update report.');
      },
    });
  }
}
