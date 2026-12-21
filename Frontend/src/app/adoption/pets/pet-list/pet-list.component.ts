import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AdoptionApiService } from '../../services/adoption-api.service';
import { AuthService } from '../../../core/services/auth.service';
import { Pet, PetStatus, PetType } from '../../models/adoption.models';

@Component({
  selector: 'app-pet-list',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './pet-list.component.html',
  styleUrl: './pet-list.component.css',
})
export class PetListComponent implements OnInit {
  private api  = inject(AdoptionApiService);
  protected auth = inject(AuthService);

  pets         = signal<Pet[]>([]);
  loading      = signal(true);
  error        = signal('');
  totalPages   = signal(0);
  currentPage  = signal(0);
  totalItems   = signal(0);

  // Filters
  selectedStatus = signal<PetStatus | ''>('AVAILABLE');
  selectedType   = signal<PetType | ''>('');

  readonly petTypes: PetType[] = ['DOG', 'CAT', 'BIRD', 'RABBIT', 'OTHER'];
  readonly pageSize = 9;

  get isShelter(): boolean {
    return this.auth.currentUser()?.role === 'SHELTER';
  }

  ngOnInit(): void {
    this.load();
  }

  load(page = 0): void {
    this.loading.set(true);
    this.error.set('');

    const status = this.selectedStatus() || undefined;
    const type   = this.selectedType()   || undefined;

    this.api.getPets(status as PetStatus, type as PetType, page, this.pageSize).subscribe({
      next: (res) => {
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

  applyFilters(): void {
    this.load(0);
  }

  resetFilters(): void {
    this.selectedStatus.set('AVAILABLE');
    this.selectedType.set('');
    this.load(0);
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages()) return;
    this.load(page);
  }

  pages(): number[] {
    return Array.from({ length: this.totalPages() }, (_, i) => i);
  }

  ageLabel(months: number | undefined): string {
    if (months == null) return 'Age unknown';
    if (months < 12) return `${months}mo`;
    const y = Math.floor(months / 12);
    const m = months % 12;
    return m > 0 ? `${y}y ${m}mo` : `${y}y`;
  }

  statusClass(status: PetStatus): string {
    return { AVAILABLE: 'status-available', PENDING: 'status-pending', ADOPTED: 'status-adopted' }[status] ?? '';
  }
}
