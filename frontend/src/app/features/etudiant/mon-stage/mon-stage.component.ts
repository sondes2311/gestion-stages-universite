import {
  Component,
  OnInit,
  inject,
  signal,
  computed
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { finalize } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';

import { Stage } from '../../../core/models/stage.model';
import { StatutStage } from '../../../core/models/statut-stage.model';

@Component({
  selector: 'app-student-internship',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './mon-stage.component.html',
  styleUrl: './mon-stage.component.scss'
})
export class StudentInternshipComponent implements OnInit {

  private readonly stageService = inject(StageService);

  // Data
  readonly internship = signal<Stage | null>(null);

  // States
  readonly loading = signal(false);
  readonly errorMessage = signal('');

  // Internship duration in calendar days
  readonly duration = computed(() => {

    const internship = this.internship();

    if (!internship) {
      return 0;
    }

    const start = new Date(internship.dateDebut).getTime();
    const end = new Date(internship.dateFin).getTime();

    return Math.max(
      0,
      Math.round((end - start) / 86400000)
    );
  });

  ngOnInit(): void {
    this.loadInternship();
  }

  // Load student's internship
  loadInternship(): void {

    if (this.loading()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.stageService
      .findAll()
      .pipe(
        finalize(() => this.loading.set(false))
      )
      .subscribe({

        next: data => {

          this.internship.set(data[0] ?? null);
        },

        error: (error: HttpErrorResponse) => {

          this.internship.set(null);

          this.errorMessage.set(
            error.error?.message ||
            'Unable to load your internship.'
          );
        }
      });
  }

  getStatusLabel(status: StatutStage): string {
    const m: Record<StatutStage, string> = { EN_COURS: 'In progress', TERMINE: 'Completed', VALIDE: 'Validated', ABANDONNE: 'Abandoned' };
    return m[status] ?? status;
  }

  getStatusClass(status: StatutStage): string {
    const m: Record<StatutStage, string> = { EN_COURS: 'badge-en-cours', TERMINE: 'badge-termine', VALIDE: 'badge-valide', ABANDONNE: 'badge-abandonne' };
    return m[status] ?? '';
  }
}
