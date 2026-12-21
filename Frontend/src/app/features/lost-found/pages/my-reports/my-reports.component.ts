import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SignalementService } from '../../services/signalement.service';
import { SignalementResponse, Page } from '../../models/signalement.models';

@Component({
  selector: 'app-my-reports',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './my-reports.component.html',
  styleUrl: './my-reports.component.css',
})
export class MyReportsComponent implements OnInit {
  private svc = inject(SignalementService);

  reports     = signal<SignalementResponse[]>([]);
  loading     = signal(true);
  error       = signal('');
  pageData    = signal<Page<SignalementResponse> | null>(null);
  currentPage = 0;
  closingId   = signal<number | null>(null);

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading.set(true);
    this.svc.getMyReports(this.currentPage).subscribe({
      next: (page) => {
        this.pageData.set(page);
        this.reports.set(page.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load your reports.');
        this.loading.set(false);
      },
    });
  }

  close(report: SignalementResponse): void {
    if (!confirm('Mark this report as closed?')) return;
    this.closingId.set(report.id);
    this.svc.close(report.id).subscribe({
      next: () => { this.closingId.set(null); this.load(); },
      error: () => { this.closingId.set(null); alert('Could not close the report.'); },
    });
  }

  goToPage(p: number): void { this.currentPage = p; this.load(); }

  get totalPages(): number { return this.pageData()?.totalPages ?? 0; }
  get pages(): number[]    { return Array.from({ length: this.totalPages }, (_, i) => i); }

  formatDate(d: string): string {
    return new Date(d).toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' });
  }
}
