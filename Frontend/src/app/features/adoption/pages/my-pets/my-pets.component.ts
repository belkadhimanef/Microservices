import { Component, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TitleCasePipe } from '@angular/common';
import { AdoptionService } from '../../services/adoption.service';
import { Pet } from '../../models/adoption.models';

@Component({
  selector: 'app-my-pets',
  standalone: true,
  imports: [RouterLink, TitleCasePipe],
  templateUrl: './my-pets.component.html',
  styleUrl: './my-pets.component.css',
})
export class MyPetsComponent implements OnInit {
  private svc = inject(AdoptionService);

  pets    = signal<Pet[]>([]);
  loading = signal(true);
  error   = signal('');

  ngOnInit(): void {
    this.svc.getMyPets().subscribe({
      next:  pets => { this.pets.set(pets); this.loading.set(false); },
      error: ()   => { this.error.set('Failed to load your pet listings.'); this.loading.set(false); },
    });
  }

  typeEmoji(type: string): string {
    return ({ DOG:'🐕', CAT:'🐈', BIRD:'🦜', RABBIT:'🐇', OTHER:'🐾' } as Record<string,string>)[type] ?? '🐾';
  }

  statusClass(s: string): string {
    return ({ AVAILABLE:'badge-available', PENDING:'badge-pending', ADOPTED:'badge-adopted' } as Record<string,string>)[s] ?? '';
  }

  ageLabel(months?: number): string {
    if (months == null) return 'Age N/A';
    if (months < 12) return `${months}mo`;
    const y = Math.floor(months / 12), m = months % 12;
    return m ? `${y}y ${m}mo` : `${y}y`;
  }
}
