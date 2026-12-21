import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { SignalementService } from '../../services/signalement.service';
import { AuthService } from '../../../../core/services/auth.service';
import { SignalementResponse } from '../../models/signalement.models';

@Component({
  selector: 'app-report-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './report-detail.component.html',
  styleUrl: './report-detail.component.css',
})
export class ReportDetailComponent implements OnInit {
  private route  = inject(ActivatedRoute);
  private router = inject(Router);
  private svc    = inject(SignalementService);
  protected auth = inject(AuthService);

  report   = signal<SignalementResponse | null>(null);
  loading  = signal(true);
  error    = signal('');
  closing  = signal(false);
  selectedPhoto = signal<string | null>(null);

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.svc.getById(id).subscribe({
      next: (r) => { this.report.set(r); this.loading.set(false); },
      error: () => { this.error.set('Report not found.'); this.loading.set(false); },
    });
  }

  get isOwner(): boolean {
    const userId = this.auth.currentUser()?.userId;
    return userId !== undefined && userId === this.report()?.utilisateurId;
  }

  closeReport(): void {
    if (!confirm('Mark this report as closed?')) return;
    this.closing.set(true);
    this.svc.close(this.report()!.id).subscribe({
      next: (updated) => { this.report.set(updated); this.closing.set(false); },
      error: () => { this.closing.set(false); alert('Could not close the report.'); },
    });
  }

  openPhoto(url: string): void  { this.selectedPhoto.set(url); }
  closePhoto(): void            { this.selectedPhoto.set(null); }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-GB', {
      day: '2-digit', month: 'long', year: 'numeric',
    });
  }
}
