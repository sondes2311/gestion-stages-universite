import {
  Component,
  OnInit,
  inject,
  signal,
  computed
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, switchMap, of } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { ObservationService } from '../../../core/services/observation.service';

import { Stage } from '../../../core/models/stage.model';
import { Observation } from '../../../core/models/observation.model';

@Component({
  selector: 'app-student-observations',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './observations.component.html',
  styleUrl: './observations.component.scss'
})
export class StudentObservationsComponent implements OnInit {

  private readonly stageService = inject(StageService);
  private readonly observationService =
    inject(ObservationService);

  readonly internship = signal<Stage | null>(null);
  readonly observations = signal<Observation[]>([]);

  readonly loading = signal(false);
  readonly errorMessage = signal('');
  readonly searchTerm = signal('');

  readonly filteredObservations = computed(() => {

    const term = this.searchTerm().trim().toLowerCase();

    return [...this.observations()]
      .filter(observation =>
        observation.contenu.toLowerCase().includes(term)
      )
      .sort((a, b) =>
        b.date.localeCompare(a.date) ||
        b.id - a.id
      );
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered observations

  readonly totalItems = computed(() =>
    this.filteredObservations().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Observations displayed on the current page

  readonly paginatedObservations = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredObservations().slice(start, start + this.pageSize());
  });

  // First displayed observation

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed observation

  readonly endIndex = computed(() =>
    Math.min(this.activePage() * this.pageSize(), this.totalItems())
  );

  // Visible page numbers

  readonly visiblePages = computed(() => {
    const total = this.totalPages();
    const current = this.activePage();
    const start = Math.max(1, Math.min(current - 2, total - 4));
    const end = Math.min(total, start + 4);
    return Array.from(
      { length: end - start + 1 },
      (_, index) => start + index
    );
  });

  ngOnInit(): void {
    this.loadObservations();
  }

  // Load student's observations
  loadObservations(): void {

    if (this.loading()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.stageService.findAll()
      .pipe(
        switchMap(stages => {

          const stage = stages[0] ?? null;

          this.internship.set(stage);

          return stage
            ? this.observationService.findByStageId(stage.id)
            : of([] as Observation[]);
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: data => {
          this.observations.set(data);
          this.currentPage.set(1);
        },
        error: (error: HttpErrorResponse) => {

          this.observations.set([]);

          this.errorMessage.set(
            error.error?.message ||
            'Unable to load observations.'
          );
        }
      });
  }

  // Search observations
  search(event: Event): void {

    const input = event.target as HTMLInputElement;

    this.searchTerm.set(input.value);
    this.currentPage.set(1);
  }

  // =========================================
  // PAGINATION METHODS
  // =========================================

  goToPage(page: number): void {
    if (!Number.isInteger(page) || page < 1 || page > this.totalPages()) return;
    this.currentPage.set(page);
  }

  firstPage(): void { this.goToPage(1); }

  previousPage(): void { this.goToPage(this.activePage() - 1); }

  nextPage(): void { this.goToPage(this.activePage() + 1); }

  lastPage(): void { this.goToPage(this.totalPages()); }

  changePageSize(event: Event): void {
    const size = Number((event.target as HTMLSelectElement).value);
    if (!this.pageSizeOptions.includes(size)) return;
    this.pageSize.set(size);
    this.currentPage.set(1);
  }
}
