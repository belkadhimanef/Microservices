import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AdoptionService } from '../../services/adoption.service';
import { AdoptionRequest } from '../../models/adoption.models';

@Component({
  selector: 'app-my-requests',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './my-requests.component.html',
  styleUrl: './my-requests.component.css',
})
export class MyRequestsComponent implements OnInit {
  private svc = inject(AdoptionService);

  requests  = signal<AdoptionRequest[]>([]);
  loading   = signal(true);
  error     = signal('');
  cancellingId = signal<number | null>(null);

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading.set(true);
    this.svc.getMyRequests().subscribe({
      next:  reqs => { this.requests.set(reqs); this.loading.set(false); },
      error: ()   => { this.error.set('Failed to load your requests.'); this.loading.set(false); },
    });
  }

  cancel(id: number): void {
    if (!confirm('Cancel this adoption request?')) return;
    this.cancellingId.set(id);
    this.svc.cancelRequest(id).subscribe({
      next: () => {
        this.cancellingId.set(null);
        this.requests.update(list => list.filter(r => r.id !== id));
      },
      error: err => {
        this.cancellingId.set(null);
        this.error.set(err?.error?.message ?? 'Could not cancel request.');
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
