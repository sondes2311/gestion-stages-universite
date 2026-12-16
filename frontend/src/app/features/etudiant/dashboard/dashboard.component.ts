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

import {
  forkJoin,
  finalize,
  of,
  catchError
} from 'rxjs';

import { AuthService } from '../../../core/services/auth.service';
import { StageService } from '../../../core/services/stage.service';
import { LivrableService } from '../../../core/services/livrable.service';
import { ReunionService } from '../../../core/services/reunion.service';
import { ObservationService } from '../../../core/services/observation.service';

import { Stage } from '../../../core/models/stage.model';
import { Livrable } from '../../../core/models/livrable.model';
import { Reunion } from '../../../core/models/reunion.model';
import { Observation } from '../../../core/models/observation.model';
import { StatutStage } from '../../../core/models/statut-stage.model';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class StudentDashboardComponent implements OnInit {

  private readonly authService = inject(AuthService);
  private readonly stageService = inject(StageService);
  private readonly deliverableService = inject(LivrableService);
  private readonly meetingService = inject(ReunionService);
  private readonly observationService = inject(ObservationService);

  // Data
  readonly user = this.authService.utilisateur;

  readonly internship = signal<Stage | null>(null);

  readonly deliverables = signal<Livrable[] | null>(null);
  readonly meetings = signal<Reunion[] | null>(null);
  readonly observations = signal<Observation[] | null>(null);

  // States
  readonly loading = signal(false);
  readonly loadingDetails = signal(false);

  readonly errorMessage = signal('');
  readonly detailsError = signal('');

  // Statistics
  readonly progress = computed(() =>
    this.internship()?.pourcentageAvancement ?? 0
  );

  readonly totalDeliverables = computed(() =>
    this.deliverables()?.length ?? null
  );

  readonly totalMeetings = computed(() =>
    this.meetings()?.length ?? null
  );

  readonly totalObservations = computed(() =>
    this.observations()?.length ?? null
  );

  // Upcoming meeting
  readonly nextMeeting = computed(() => {

    const now = Date.now();

    return [...(this.meetings() ?? [])]
      .filter(meeting =>
        new Date(meeting.dateHeure).getTime() > now
      )
      .sort((a, b) =>
        new Date(a.dateHeure).getTime() -
        new Date(b.dateHeure).getTime()
      )[0] ?? null;
  });

  // Latest observation
  readonly latestObservation = computed(() =>

    [...(this.observations() ?? [])]
      .sort((a, b) =>
        b.date.localeCompare(a.date) ||
        b.id - a.id
      )[0] ?? null
  );

  ngOnInit(): void {
    this.loadInternship();
  }

  // Load student's internship
  loadInternship(): void {

    if (this.loading() || this.loadingDetails()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');
    this.detailsError.set('');

    this.internship.set(null);
    this.deliverables.set(null);
    this.meetings.set(null);
    this.observations.set(null);

    this.stageService
      .findAll()
      .pipe(
        finalize(() => this.loading.set(false))
      )
      .subscribe({

        next: data => {

          const internship = data[0] ?? null;

          this.internship.set(internship);

          if (internship) {
            this.loadDetails(internship.id);
          }
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Unable to load your internship.'
          );
        }
      });
  }

  // Load internship details
  loadDetails(stageId: number): void {

    if (this.loadingDetails()) {
      return;
    }

    this.loadingDetails.set(true);
    this.detailsError.set('');

    forkJoin({

      deliverables: this.deliverableService
        .findByStageId(stageId)
        .pipe(catchError(() => of(null))),

      meetings: this.meetingService
        .findByStageId(stageId)
        .pipe(catchError(() => of(null))),

      observations: this.observationService
        .findByStageId(stageId)
        .pipe(catchError(() => of(null)))

    })
    .pipe(
      finalize(() => this.loadingDetails.set(false))
    )
    .subscribe({

      next: data => {

        this.deliverables.set(data.deliverables);
        this.meetings.set(data.meetings);
        this.observations.set(data.observations);

        if (
          data.deliverables === null ||
          data.meetings === null ||
          data.observations === null
        ) {

          this.detailsError.set(
            'Some information is temporarily unavailable.'
          );
        }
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
