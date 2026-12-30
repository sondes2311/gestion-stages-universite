import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, switchMap, of } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { LivrableService } from '../../../core/services/livrable.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { Stage } from '../../../core/models/stage.model';
import { Livrable, LivrableRequest } from '../../../core/models/livrable.model';

@Component({
  selector: 'app-student-deliverables',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './livrables.component.html',
  styleUrl: './livrables.component.scss'
})
export class StudentDeliverablesComponent implements OnInit {

  private readonly stageService = inject(StageService);
  private readonly deliverableService = inject(LivrableService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(FormBuilder);

  readonly internship = signal<Stage | null>(null);
  readonly deliverables = signal<Livrable[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly showForm = signal(false);
  readonly formError = signal('');
  readonly searchTerm = signal('');
readonly deliverableForm = this.fb.nonNullable.group({
  nom: ['', [
    Validators.required,
    Validators.maxLength(255)
  ]],

  type: ['PDF', [
    Validators.required,
    Validators.pattern(/^(PDF|GIT|PREUVE|AUTRE)$/)
  ]],

  lienUrl: ['', [
    Validators.required,
    Validators.maxLength(255),
    Validators.pattern(/^https?:\/\/\S+$/i)
  ]]
});

  readonly filteredDeliverables = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    return [...this.deliverables()]
      .filter(d => `${d.nom} ${d.lienUrl}`.toLowerCase().includes(term))
      .sort((a, b) => b.dateDepot.localeCompare(a.dateDepot) || b.id - a.id);
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered deliverables

  readonly totalItems = computed(() =>
    this.filteredDeliverables().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Deliverables displayed on the current page

  readonly paginatedDeliverables = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredDeliverables().slice(start, start + this.pageSize());
  });

  // First displayed deliverable

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed deliverable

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

  ngOnInit(): void { this.loadDeliverables(); }

  loadDeliverables(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.stageService.findAll()
      .pipe(
        switchMap(stages => {
          const stage = stages[0] ?? null;
          this.internship.set(stage);
          return stage ? this.deliverableService.findByStageId(stage.id) : of([] as Livrable[]);
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: data => {
          this.deliverables.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) => {
          this.deliverables.set([]);
          this.toast.error(err.error?.message || 'Unable to load deliverables.');
        }
      });
  }

  search(event: Event): void {
    this.searchTerm.set((event.target as HTMLInputElement).value);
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

  isSafeLink(link: string): boolean {
    try { const u = new URL(link); return u.protocol === 'https:' || u.protocol === 'http:'; }
    catch { return false; }
  }

getTypeClass(type: string): string {

  switch (type) {
    case 'PDF':
      return 'text-bg-danger';

    case 'GIT':
      return 'text-bg-dark';

    case 'PREUVE':
      return 'text-bg-success';

    default:
      return 'text-bg-secondary';
  }
}

  openCreateForm(): void {
    if (!this.internship() || this.loading() || this.saving()) return;
    this.formError.set('');
this.deliverableForm.reset({
  nom: '',
  type: 'PDF',
  lienUrl: ''
});    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false);
    this.formError.set('');
    this.deliverableForm.reset();
  }

save(): void {
  const stage = this.internship();

  if (!stage || this.saving()) return;

  this.formError.set('');

  const c = this.deliverableForm.controls;

  c.nom.setValue(c.nom.value.trim());
  c.lienUrl.setValue(c.lienUrl.value.trim());

  if (this.deliverableForm.invalid) {
    this.deliverableForm.markAllAsTouched();

    this.formError.set(
      'Please enter a name, a valid type and a valid HTTP or HTTPS link.'
    );

    return;
  }

  const data: LivrableRequest = this.deliverableForm.getRawValue();

  if (!this.isSafeLink(data.lienUrl)) {
    this.formError.set('The provided link is invalid.');
    return;
  }

  this.saving.set(true);

  this.deliverableService.create(stage.id, data)
    .pipe(
      finalize(() => this.saving.set(false))
    )
    .subscribe({

      next: () => {
        this.toast.success('Deliverable added successfully.');

        this.showForm.set(false);

        this.deliverableForm.reset({
          nom: '',
          type: 'PDF',
          lienUrl: ''
        });

        this.loadDeliverables();
      },

      error: (err: HttpErrorResponse) => {
        console.error('Validation error:', err.error);

        this.formError.set(
          err.error?.message || 'Unable to add the deliverable.'
        );
      }

    });
}

  async deleteDeliverable(deliverable: Livrable): Promise<void> {
    if (this.saving() || this.loading()) return;
    const ok = await this.confirm.confirm(`Delete "${deliverable.nom}"?`);
    if (!ok) return;
    this.saving.set(true);
    this.deliverableService.delete(deliverable.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Deliverable deleted successfully.'); this.loadDeliverables(); },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to delete the deliverable.')
      });
  }
}
