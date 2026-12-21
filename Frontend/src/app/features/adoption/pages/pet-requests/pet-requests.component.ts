import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AdoptionService } from '../../services/adoption.service';
import { AdoptionRequest } from '../../models/adoption.models';

@Component({
  selector: 'app-pet-requests',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './pet-requests.component.html',
  styleUrl: './pet-requests.component.css',
})
export class PetRequestsComponent implements OnInit {
  private svc   = inject(AdoptionService);
  private route = inject(ActivatedRoute);

  petId     = signal(0);
  requests  = signal<AdoptionRequest[]>([]);
  loading   = signal(true);
  error     = signal('');
  actionId  = signal<number | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('petId'));
    this.petId.set(id);
    this.loadRequests(id);
  }

  loadRequests(petId: number): void {
    this.loading.set(true);
    this.svc.getRequestsForPet(petId).subscribe({
      next:  reqs => { this.requests.set(reqs); this.loading.set(false); },
      error: err  => { this.error.set(err?.error?.message ?? 'Failed to load requests.'); this.loading.set(false); },
    });
  }

  approve(id: number): void {
    if (!confirm('Approve this request? All other pending requests will be rejected.')) return;
    this.actionId.set(id);
    this.svc.approveRequest(id).subscribe({
      next: updated => {
        this.actionId.set(null);
        // Refresh whole list to reflect auto-rejection of others
        this.loadRequests(this.petId());
      },
      error: err => {
        this.actionId.set(null);
        this.error.set(err?.error?.message ?? 'Could not approve request.');
      },
    });
  }

  reject(id: number): void {
    if (!confirm('Reject this adoption request?')) return;
    this.actionId.set(id);
    this.svc.rejectRequest(id).subscribe({
      next: updated => {
        this.actionId.set(null);
        this.requests.update(list => list.map(r => r.id === id ? updated : r));
      },
      error: err => {
        this.actionId.set(null);
        this.error.set(err?.error?.message ?? 'Could not reject request.');
      },
    });
  }

  statusClass(s: string): string {
    return ({ PENDING:'badge-pending', APPROVED:'badge-approved', REJECTED:'badge-rejected' } as Record<string,string>)[s] ?? '';
  }

  formatDate(d: string): string {
    return new Date(d).toLocaleDateString('en-GB', { day:'2-digit', month:'short', year:'numeric' });
  }
}
