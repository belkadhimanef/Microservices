import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { SlicePipe } from '@angular/common';
import { SignalementService } from '../../services/signalement.service';
import {
  SignalementResponse,
  SignalementFilter,
  TypeSignalement,
  StatutSignalement,
  Page,
} from '../../models/signalement.models';

@Component({
  selector: 'app-lost-found-home',
  standalone: true,
  imports: [RouterLink, FormsModule, SlicePipe],
  templateUrl: './lost-found-home.component.html',
  styleUrl: './lost-found-home.component.css',
})
export class LostFoundHomeComponent implements OnInit {
  private svc = inject(SignalementService);

  reports  = signal<SignalementResponse[]>([]);
  loading  = signal(true);
  error    = signal('');
  pageData = signal<Page<SignalementResponse> | null>(null);

  // Filter state
  keyword = '';
  type: TypeSignalement | '' = '';
  espece = '';
  statut: StatutSignalement | '' = '';
  currentPage = 0;
  pageSize = 9;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');

    const filter: SignalementFilter = {
      page: this.currentPage,
      size: this.pageSize,
    };
    if (this.keyword) filter.keyword = this.keyword;
    if (this.type)    filter.type    = this.type;
    if (this.espece)  filter.espece  = this.espece;
    if (this.statut)  filter.statut  = this.statut;

    this.svc.getAll(filter).subscribe({
      next: (page) => {
        this.pageData.set(page);
        this.reports.set(page.content);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load reports. Please try again.');
        this.loading.set(false);
      },
    });
  }

  search(): void {
    this.currentPage = 0;
    this.load();
  }

  reset(): void {
    this.keyword = '';
    this.type = '';
    this.espece = '';
    this.statut = '';
    this.currentPage = 0;
    this.load();
  }

  goToPage(page: number): void {
    this.currentPage = page;
    this.load();
  }

  get totalPages(): number {
    return this.pageData()?.totalPages ?? 0;
  }

  get pages(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i);
  }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-GB', {
      day: '2-digit', month: 'short', year: 'numeric',
    });
  }
}
