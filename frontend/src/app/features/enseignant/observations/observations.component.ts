import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { ObservationService } from '../../../core/services/observation.service';
import { ToastService } from '../../../core/services/toast.service';
import { Stage } from '../../../core/models/stage.model';
import { Observation, ObservationRequest } from '../../../core/models/observation.model';

@Component({
  selector: 'app-teacher-observations',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './observations.component.html',
  styleUrl: './observations.component.scss'
})
export class TeacherObservationsComponent implements OnInit {

  private readonly stageService      = inject(StageService);
  private readonly observationService = inject(ObservationService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly internships = signal<Stage[]>([]);
  readonly observations = signal<Observation[]>([]);
  readonly selectedStageId = signal<number | null>(null);

  readonly loading = signal(false);
  readonly loadingObservations = signal(false);
  readonly saving = signal(false);
  readonly formError = signal('');

  readonly observationForm = this.fb.nonNullable.group({
    contenu: ['', [Validators.required, Validators.maxLength(255)]]
  });

  readonly selectedInternship = computed(() =>
    this.internships().find(i => i.id === this.selectedStageId()) ?? null
  );

  readonly sortedObservations = computed(() =>
    [...this.observations()].sort((a, b) =>
      b.date.localeCompare(a.date) || b.id - a.id
    )
  );

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of observations

  readonly totalItems = computed(() =>
    this.sortedObservations().length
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
    return this.sortedObservations().slice(start, start + this.pageSize());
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

  ngOnInit(): void { this.loadInternships(); }

  loadInternships(): void {
    if (this.loading() || this.loadingObservations() || this.saving()) return;
    this.loading.set(true);
    this.stageService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.internships.set(data);
          const cur = this.selectedStageId();
          const sel = data.find(i => i.id === cur) ?? data[0];
          if (sel) { this.selectedStageId.set(sel.id); this.loadObservations(sel.id); }
          else { this.selectedStageId.set(null); this.observations.set([]); }
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load internships.')
      });
  }

  selectInternship(event: Event): void {
    if (this.saving() || this.loadingObservations()) return;
    const id = Number((event.target as HTMLSelectElement).value);
    this.observations.set([]);
    this.observationForm.reset();
    this.formError.set('');
    if (!this.internships().some(i => i.id === id)) { this.selectedStageId.set(null); return; }
    this.selectedStageId.set(id);
    this.currentPage.set(1);
    this.loadObservations(id);
  }

  loadObservations(stageId: number): void {
    if (this.loadingObservations()) return;
    this.loadingObservations.set(true);
    this.observationService.findByStageId(stageId)
      .pipe(finalize(() => this.loadingObservations.set(false)))
      .subscribe({
        next: data => {
          this.observations.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) => {
          this.observations.set([]);
          this.toast.error(err.error?.message || 'Unable to load observations.');
        }
      });
  }

  getCharacterCount(): number {
    return this.observationForm.controls.contenu.value.length;
  }

  save(): void {
    if (this.saving() || this.loadingObservations()) return;
    this.formError.set('');
    const stageId = this.selectedStageId();
    if (stageId === null) return;
    const control = this.observationForm.controls.contenu;
    control.setValue(control.value.trim());
    if (this.observationForm.invalid) {
      this.observationForm.markAllAsTouched();
      this.formError.set('Please enter an observation between 1 and 255 characters.');
      return;
    }
    const data: ObservationRequest = { contenu: control.value };
    this.saving.set(true);
    this.observationService.create(stageId, data)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Observation added successfully.'); this.observationForm.reset(); this.loadObservations(stageId); },
        error: (err: HttpErrorResponse) =>
          this.formError.set(err.error?.message || 'Unable to add the observation.')
      });
  }
}
