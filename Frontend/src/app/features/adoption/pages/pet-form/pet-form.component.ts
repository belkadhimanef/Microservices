import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { TitleCasePipe } from '@angular/common';
import { AdoptionService } from '../../services/adoption.service';
import { PetType, PetGender } from '../../models/adoption.models';

@Component({
  selector: 'app-pet-form',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, TitleCasePipe],
  templateUrl: './pet-form.component.html',
  styleUrl: './pet-form.component.css',
})
export class PetFormComponent implements OnInit {
  private svc    = inject(AdoptionService);
  private route  = inject(ActivatedRoute);
  private router = inject(Router);
  private fb     = inject(FormBuilder);

  isEdit      = signal(false);
  petId       = signal<number | null>(null);
  loading     = signal(false);
  loadError   = signal('');
  saving      = signal(false);
  error       = signal('');

  selectedImage: File | null = null;
  previewUrl    = signal<string | null>(null);

  readonly petTypes:   PetType[]   = ['DOG', 'CAT', 'BIRD', 'RABBIT', 'OTHER'];
  readonly petGenders: PetGender[] = ['MALE', 'FEMALE'];

  form = this.fb.group({
    name:        ['', [Validators.required, Validators.maxLength(100)]],
    type:        ['DOG' as PetType, Validators.required],
    breed:       ['', Validators.maxLength(100)],
    ageMonths:   [null as number | null, Validators.min(0)],
    gender:      ['MALE' as PetGender, Validators.required],
    description: ['', Validators.maxLength(1000)],
  });

  get f() { return this.form.controls; }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit.set(true);
      this.petId.set(Number(id));
      this.loading.set(true);
      this.svc.getPetById(Number(id)).subscribe({
        next: pet => {
          this.form.patchValue({
            name:        pet.name,
            type:        pet.type,
            breed:       pet.breed   ?? '',
            ageMonths:   pet.ageMonths ?? null,
            gender:      pet.gender,
            description: pet.description ?? '',
          });
          if (pet.imageUrl) this.previewUrl.set(pet.imageUrl);
          this.loading.set(false);
        },
        error: () => { this.loadError.set('Could not load pet data.'); this.loading.set(false); },
      });
    }
  }

  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file  = input.files?.[0];
    if (!file) return;
    if (!file.type.startsWith('image/')) { this.error.set('Please select an image file.'); return; }
    if (file.size > 10 * 1024 * 1024)   { this.error.set('Image must be smaller than 10 MB.'); return; }
    this.selectedImage = file;
    this.error.set('');
    const reader = new FileReader();
    reader.onload = () => this.previewUrl.set(reader.result as string);
    reader.readAsDataURL(file);
    input.value = '';
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.saving.set(true);
    this.error.set('');

    const v = this.form.getRawValue();
    const payload = {
      name:        v.name!,
      type:        v.type!,
      breed:       v.breed   || undefined,
      ageMonths:   v.ageMonths ?? undefined,
      gender:      v.gender!,
      description: v.description || undefined,
    };

    const request$ = this.isEdit()
      ? this.svc.updatePet(this.petId()!, payload, this.selectedImage ?? undefined)
      : this.svc.createPet(payload,              this.selectedImage ?? undefined);

    request$.subscribe({
      next: pet => this.router.navigate(['/adoption', pet.id]),
      error: err => {
        this.saving.set(false);
        this.error.set(err?.error?.message ?? 'Could not save pet. Please try again.');
      },
    });
  }
}
