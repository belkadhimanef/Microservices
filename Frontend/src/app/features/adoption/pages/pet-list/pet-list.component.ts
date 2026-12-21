import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TitleCasePipe } from '@angular/common';
import { AdoptionService } from '../../services/adoption.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Pet, PetStatus, PetType } from '../../models/adoption.models';

@Component({
  selector: 'app-pet-list',
  standalone: true,
  imports: [RouterLink, FormsModule, TitleCasePipe],
  templateUrl: './pet-list.component.html',
  styleUrl: './pet-list.component.css',
})
export class PetListComponent implements OnInit {
  private svc    = inject(AdoptionService);
  protected auth = inject(AuthService);

  pets        = signal<Pet[]>([]);
  loading     = signal(true);
  error       = signal('');
  totalPages  = signal(0);
  currentPage = signal(0);
  totalItems  = signal(0);

  filterStatus: PetStatus | '' = 'AVAILABLE';
  filterType:   PetType   | '' = '';

  readonly petTypes: PetType[] = ['DOG', 'CAT', 'BIRD', 'RABBIT', 'OTHER'];
  readonly pageSize = 9;

  get role(): string { return this.auth.currentUser()?.role ?? ''; }
  get isShelter(): boolean { return this.role === 'SHELTER'; }

  ngOnInit(): void { this.load(0); }

  load(page: number): void {
    this.loading.set(true);
    this.error.set('');
    this.svc.getPets(
      this.filterStatus || undefined,
      this.filterType   || undefined,
      page, this.pageSize
    ).subscribe({
      next: res => {
        this.pets.set(res.content);
        this.totalPages.set(res.totalPages);
        this.currentPage.set(res.number);
        this.totalItems.set(res.totalElements);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Failed to load pets. Please try again.');
        this.loading.set(false);
      },
    });
  }

  search(): void  { this.load(0); }
  reset(): void   { this.filterStatus = 'AVAILABLE'; this.filterType = ''; this.load(0); }
  goToPage(p: number): void { if (p >= 0 && p < this.totalPages()) this.load(p); }
  pages(): number[] { return Array.from({ length: this.totalPages() }, (_, i) => i); }

  ageLabel(months?: number): string {
    if (months == null) return 'Age N/A';
    if (months < 12) return `${months}mo`;
    const y = Math.floor(months / 12), m = months % 12;
    return m ? `${y}y ${m}mo` : `${y}y`;
  }

  typeEmoji(type: string): string {
    const map: Record<string, string> = { DOG:'🐕', CAT:'🐈', BIRD:'🦜', RABBIT:'🐇', OTHER:'🐾' };
    return map[type] ?? '🐾';
  }

  statusClass(s: PetStatus): string {
    return { AVAILABLE:'badge-available', PENDING:'badge-pending', ADOPTED:'badge-adopted' }[s] ?? '';
  }
}
