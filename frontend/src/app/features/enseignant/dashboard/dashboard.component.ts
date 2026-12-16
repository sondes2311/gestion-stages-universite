import {
  Component,
  OnInit,
  inject,
  signal,
  computed
} from '@angular/core';

import { RouterLink } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { finalize } from 'rxjs';

import {
  AuthService
} from '../../../core/services/auth.service';

import {
  StageService
} from '../../../core/services/stage.service';

import {
  Stage
} from '../../../core/models/stage.model';

@Component({
  selector: 'app-teacher-dashboard',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class TeacherDashboardComponent implements OnInit {

  private readonly authService = inject(AuthService);

  private readonly stageService = inject(StageService);


  // Data
  readonly user = this.authService.utilisateur;

  readonly internships = signal<Stage[]>([]);


  // States
  readonly loading = signal(false);

  readonly errorMessage = signal('');


  // Statistics
  readonly totalInternships = computed(() =>
    this.internships().length
  );


  readonly activeInternships = computed(() =>

    this.internships().filter(
      internship => internship.statut === 'EN_COURS'
    ).length
  );


  readonly validatedInternships = computed(() =>

    this.internships().filter(
      internship => internship.statut === 'VALIDE'
    ).length
  );


  readonly completedInternships = computed(() =>

    this.internships().filter(
      internship => internship.statut === 'TERMINE'
    ).length
  );


  readonly averageProgress = computed(() => {

    const internships = this.internships();

    if (internships.length === 0) {
      return 0;
    }

    const total = internships.reduce(

      (sum, internship) =>
        sum + internship.pourcentageAvancement,

      0
    );

    return Math.round(
      total / internships.length
    );
  });


  ngOnInit(): void {

    this.loadInternships();
  }


  // Load assigned internships
  loadInternships(): void {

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

          this.internships.set(data);
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Unable to load supervised internships.'
          );
        }
      });
  }
}
