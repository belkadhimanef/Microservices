import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { TitleCasePipe, LowerCasePipe } from '@angular/common';
import { AdoptionService } from '../../services/adoption.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Pet } from '../../models/adoption.models';

@Component({
  selector: 'app-pet-detail',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule, TitleCasePipe, LowerCasePipe],
  templateUrl: './pet-detail.component.html',
  styleUrl: './pet-detail.component.css',
})
export class PetDetailComponent implements OnInit {
  private svc    = inject(AdoptionService);
  private route  = inject(ActivatedRoute);
  private router = inject(Router);
  private fb     = inject(FormBuilder);
  protected auth = inject(AuthService);

  pet          = signal<Pet | null>(null);
  loading      = signal(true);
  error        = signal('');
  submitting   = signal(false);
  submitOk     = signal('');
  submitError  = signal('');
  deleting     = signal(false);

  form = this.fb.group({
    message: ['', Validators.maxLength(500)],
  });

  get role()          { return this.auth.currentUser()?.role ?? ''; }
  get canAdopt()      { return this.role === 'USER' || this.role === 'VETERINARIAN'; }
  get isShelterOwner(){ return this.role === 'SHELTER' && this.pet()?.shelterId === this.auth.currentUser()?.userId; }
  get isAdmin()       { return this.role === 'ADMIN'; }
  get isAvailable()   { return this.pet()?.status === 'AVAILABLE'; }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.svc.getPetById(id).subscribe({
      next:  pet  => { this.pet.set(pet); this.loading.set(false); },
      error: err  => { this.error.set(err?.error?.message ?? 'Pet not found.'); this.loading.set(false); },
    });
  }

  submitRequest(): void {
    if (this.form.invalid) return;
    this.submitting.set(true);
    this.submitError.set('');
    const message = this.form.value.message?.trim() || undefined;
    this.svc.submitRequest({ petId: this.pet()!.id, message }).subscribe({
      next: () => {
        this.submitting.set(false);
        this.submitOk.set('Your adoption request has been submitted! 🎉');
        this.form.reset();
      },
      error: err => {
        this.submitting.set(false);
        this.submitError.set(err?.error?.message ?? 'Could not submit request. Please try again.');
      },
    });
  }

  editPet(): void {
    this.router.navigate(['/adoption/shelter/edit', this.pet()!.id]);
  }

  deletePet(): void {
    if (!confirm(`Delete "${this.pet()!.name}"? This cannot be undone.`)) return;
    this.deleting.set(true);
    this.svc.deletePet(this.pet()!.id).subscribe({
      next:  () => this.router.navigate(['/adoption/shelter/my-pets']),
      error: err => { this.deleting.set(false); this.submitError.set(err?.error?.message ?? 'Could not delete pet.'); },
    });
  }

  ageLabel(months?: number): string {
    if (months == null) return 'Unknown';
    if (months < 12) return `${months} month${months !== 1 ? 's' : ''}`;
    const y = Math.floor(months / 12), m = months % 12;
    return m ? `${y}y ${m}mo` : `${y} year${y !== 1 ? 's' : ''}`;
  }

  typeEmoji(type: string): string {
    return ({ DOG:'🐕', CAT:'🐈', BIRD:'🦜', RABBIT:'🐇', OTHER:'🐾' } as Record<string,string>)[type] ?? '🐾';
  }
}
