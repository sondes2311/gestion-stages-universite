import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { LivrableService } from '../../../core/services/livrable.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { Stage } from '../../../core/models/stage.model';
import { Livrable } from '../../../core/models/livrable.model';
import { StatutStage } from '../../../core/models/statut-stage.model';

@Component({
  selector: 'app-teacher-stages',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './stages.component.html',
  styleUrl: './stages.component.scss'
})
export class TeacherStagesComponent implements OnInit {

  private readonly stageService = inject(StageService);
  private readonly deliverableService = inject(LivrableService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);

  readonly internships = signal<Stage[]>([]);
  readonly deliverables = signal<Livrable[]>([]);
  readonly selectedInternship = signal<Stage | null>(null);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly loadingDeliverables = signal(false);
  readonly searchTerm = signal('');
  readonly selectedStatus = signal('TOUS');
  readonly deliverablesError = signal('');
  readonly showDetails = signal(false);
  readonly showDeliverables = signal(false);

  readonly filteredInternships = computed(() => {
    const term   = this.searchTerm().trim().toLowerCase();
    const status = this.selectedStatus();
    return this.internships()
      .filter(i => {
        const text = [i.sujet, i.etudiantNom, i.etudiantPrenom, i.entrepriseNom ?? ''].join(' ').toLowerCase();
        return text.includes(term) && (status === 'TOUS' || i.statut === status);
      })
      .sort((a, b) => b.dateDebut.localeCompare(a.dateDebut) || b.id - a.id);
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered internships

  readonly totalItems = computed(() =>
    this.filteredInternships().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Internships displayed on the current page

  readonly paginatedInternships = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredInternships().slice(start, start + this.pageSize());
  });

  // First displayed internship

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed internship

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

  ngOnInit(): void { this.loadInternships(); }

  loadInternships(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.stageService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.internships.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load internships.')
      });
  }

  search(event: Event): void { this.searchTerm.set((event.target as HTMLInputElement).value); this.currentPage.set(1); }
  filterByStatus(event: Event): void { this.selectedStatus.set((event.target as HTMLSelectElement).value); this.currentPage.set(1); }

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

  getStatusLabel(s: StatutStage): string {
    const m: Record<StatutStage, string> = { EN_COURS: 'In progress', TERMINE: 'Completed', VALIDE: 'Validated', ABANDONNE: 'Abandoned' };
    return m[s] ?? s;
  }

  getStatusClass(s: StatutStage): string {
    const m: Record<StatutStage, string> = { EN_COURS: 'badge-en-cours', TERMINE: 'badge-termine', VALIDE: 'badge-valide', ABANDONNE: 'badge-abandonne' };
    return m[s] ?? '';
  }

  viewDetails(i: Stage): void { this.selectedInternship.set(i); this.showDetails.set(true); }
  closeDetails(): void { this.showDetails.set(false); this.selectedInternship.set(null); }

  canValidate(i: Stage): boolean {
    return i.pourcentageAvancement === 100 && i.statut !== 'VALIDE' && i.statut !== 'ABANDONNE';
  }

  async validateInternship(i: Stage): Promise<void> {
    if (this.saving() || this.loading() || !this.canValidate(i)) return;
    const ok = await this.confirm.confirm(`Validate the internship of ${i.etudiantPrenom} ${i.etudiantNom}?`);
    if (!ok) return;
    this.saving.set(true);
    this.stageService.validateInternship(i.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Internship validated successfully.'); this.closeDetails(); this.loadInternships(); },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to validate this internship.')
      });
  }

  viewDeliverables(i: Stage): void {
    if (this.loadingDeliverables()) return;
    this.showDetails.set(false);
    this.selectedInternship.set(i);
    this.deliverables.set([]);
    this.deliverablesError.set('');
    this.showDeliverables.set(true);
    this.loadingDeliverables.set(true);
    this.deliverableService.findByStageId(i.id)
      .pipe(finalize(() => this.loadingDeliverables.set(false)))
      .subscribe({
        next: data => this.deliverables.set(
          [...data].sort((a, b) => b.dateDepot.localeCompare(a.dateDepot) || b.id - a.id)
        ),
        error: (err: HttpErrorResponse) =>
          this.deliverablesError.set(err.error?.message || 'Unable to load deliverables.')
      });
  }

  closeDeliverables(): void {
    if (this.loadingDeliverables()) return;
    this.showDeliverables.set(false);
    this.selectedInternship.set(null);
    this.deliverables.set([]);
  }

  isSafeLink(link: string): boolean {
    try { const u = new URL(link); return u.protocol === 'https:' || u.protocol === 'http:'; }
    catch { return false; }
  }
}
