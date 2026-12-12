import {
  Component,
  OnInit,
  inject,
  signal
} from '@angular/core';

import { DecimalPipe } from '@angular/common';

import { HttpErrorResponse } from '@angular/common/http';

import { finalize } from 'rxjs';

import { DashboardService } from '../../../core/services/dashboard.service';

import { Dashboard } from '../../../core/models/dashboard.model';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {

  private readonly dashboardService = inject(DashboardService);

  private readonly authService = inject(AuthService);

  readonly utilisateur = this.authService.utilisateur;

  readonly statistiques = signal<Dashboard | null>(null);

  readonly loading = signal(false);

  readonly errorMessage = signal('');


  ngOnInit(): void {

    this.chargerStatistiques();
  }


  chargerStatistiques(): void {

    if (this.loading()) {
      return;
    }

    this.loading.set(true);

    this.errorMessage.set('');

    this.dashboardService
      .getStatistiques()
      .pipe(
        finalize(() => this.loading.set(false))
      )
      .subscribe({

        next: data => {

          this.statistiques.set(data);
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Impossible de charger les statistiques.'
          );
        }
      });
  }
}
