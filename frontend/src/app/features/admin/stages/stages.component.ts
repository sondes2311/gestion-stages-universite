import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, forkJoin } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { EtudiantService } from '../../../core/services/etudiant.service';
import { EntrepriseService } from '../../../core/services/entreprise.service';
import { ToastService } from '../../../core/services/toast.service';
import { Stage, StageRequest } from '../../../core/models/stage.model';
import { Etudiant } from '../../../core/models/etudiant.model';
import { Entreprise } from '../../../core/models/entreprise.model';
import { StatutStage } from '../../../core/models/statut-stage.model';

@Component({
  selector: 'app-stages',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './stages.component.html',
  styleUrl: './stages.component.scss'
})
export class StagesComponent implements OnInit {

  private readonly stageService      = inject(StageService);
  private readonly etudiantService   = inject(EtudiantService);
  private readonly entrepriseService = inject(EntrepriseService);
  private readonly toast             = inject(ToastService);
  private readonly fb                = inject(FormBuilder);

  readonly stages      = signal<Stage[]>([]);
  readonly etudiants   = signal<Etudiant[]>([]);
  readonly entreprises = signal<Entreprise[]>([]);

  readonly loading        = signal(false);
  readonly saving         = signal(false);
  readonly searchTerm     = signal('');
  readonly selectedStatut = signal('TOUS');
  readonly formError      = signal('');

  readonly showForm           = signal(false);
  readonly editingId          = signal<number | null>(null);
  readonly editingEtudiantId  = signal<number | null>(null);
  readonly showDetails        = signal(false);
  readonly selectedStage      = signal<Stage | null>(null);

  readonly stageForm = this.fb.group({
    sujet:       this.fb.nonNullable.control('', [Validators.required, Validators.maxLength(255)]),
    dateDebut:   this.fb.nonNullable.control('', Validators.required),
    dateFin:     this.fb.nonNullable.control('', Validators.required),
    etudiantId:  this.fb.control<number | null>(null, [Validators.required, Validators.min(1)]),
    entrepriseId:this.fb.control<number | null>(null, [Validators.required, Validators.min(1)])
  });

  readonly totalStages      = computed(() => this.stages().length);
  readonly stagesEnCours    = computed(() => this.stages().filter(s => s.statut === 'EN_COURS').length);
  readonly stagesValides    = computed(() => this.stages().filter(s => s.statut === 'VALIDE').length);
  readonly stagesTermines   = computed(() => this.stages().filter(s => s.statut === 'TERMINE').length);
  readonly stagesAbandonnes = computed(() => this.stages().filter(s => s.statut === 'ABANDONNE').length);

  readonly filteredStages = computed(() => {
    const term   = this.searchTerm().trim().toLowerCase();
    const statut = this.selectedStatut();
    return this.stages()
      .filter(s => {
        const text = `${s.sujet} ${s.etudiantNom} ${s.etudiantPrenom} ${s.entrepriseNom ?? ''} ${s.encadrantNom ?? ''} ${s.encadrantPrenom ?? ''}`.toLowerCase();
        return text.includes(term) && (statut === 'TOUS' || s.statut === statut);
      })
      .sort((a, b) => b.dateDebut.localeCompare(a.dateDebut) || b.id - a.id);
  });

  readonly etudiantsDisponibles = computed(() => {
    const id  = this.editingId();
    const eid = this.editingEtudiantId();
    return this.etudiants().filter(e => e.stageId == null || e.stageId === id || e.id === eid);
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
    this.filteredStages().length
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

  readonly paginatedStages = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredStages().slice(start, start + this.pageSize());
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

  ngOnInit(): void { this.loadData(); }

  loadData(): void {
    if (this.loading()) return;
    this.loading.set(true);
    forkJoin({ stages: this.stageService.findAll(), etudiants: this.etudiantService.findAll(), entreprises: this.entrepriseService.findAll() })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.stages.set(data.stages);
          this.etudiants.set(data.etudiants);
          this.entreprises.set(data.entreprises);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) => this.toast.error(err.error?.message || 'Unable to load data.')
      });
  }

  search(event: Event): void { this.searchTerm.set((event.target as HTMLInputElement).value); this.currentPage.set(1); }
  filterByStatus(event: Event): void { this.selectedStatut.set((event.target as HTMLSelectElement).value); this.currentPage.set(1); }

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

  getStatutLabel(statut: StatutStage): string {
    const labels: Record<StatutStage, string> = { EN_COURS: 'In progress', TERMINE: 'Completed', VALIDE: 'Validated', ABANDONNE: 'Abandoned' };
    return labels[statut] ?? statut;
  }

  getStatutClass(statut: StatutStage): string {
    const classes: Record<StatutStage, string> = { EN_COURS: 'badge-en-cours', TERMINE: 'badge-termine', VALIDE: 'badge-valide', ABANDONNE: 'badge-abandonne' };
    return classes[statut] ?? '';
  }

  getEntrepriseImage(id: number | null): string | null {
    return this.entreprises().find(e => e.id === id)?.image ?? null;
  }

  openCreateForm(): void {
    if (this.loading() || this.saving()) return;
    this.editingId.set(null); this.editingEtudiantId.set(null); this.formError.set('');
    this.stageForm.reset({ sujet: '', dateDebut: '', dateFin: '', etudiantId: null, entrepriseId: null });
    this.showForm.set(true);
  }

  openEditForm(stage: Stage): void {
    if (this.loading() || this.saving()) return;
    this.showDetails.set(false);
    this.editingId.set(stage.id); this.editingEtudiantId.set(stage.etudiantId); this.formError.set('');
    this.stageForm.reset({ sujet: stage.sujet, dateDebut: stage.dateDebut, dateFin: stage.dateFin, etudiantId: stage.etudiantId, entrepriseId: stage.entrepriseId });
    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false); this.editingId.set(null); this.editingEtudiantId.set(null); this.formError.set(''); this.stageForm.reset();
  }

  save(): void {
    if (this.saving()) return;
    this.formError.set('');
    const c = this.stageForm.controls;
    c.sujet.setValue(c.sujet.value.trim());
    if (this.stageForm.invalid) { this.stageForm.markAllAsTouched(); this.formError.set('Please fill in all required fields correctly.'); return; }
    const form = this.stageForm.getRawValue();
    if (form.dateFin <= form.dateDebut) { this.formError.set('End date must be after the start date.'); return; }
    if (form.etudiantId === null || form.entrepriseId === null) { this.formError.set('Please select a student and a company.'); return; }
    const data: StageRequest = { sujet: form.sujet, dateDebut: form.dateDebut, dateFin: form.dateFin, etudiantId: form.etudiantId, entrepriseId: form.entrepriseId };
    const id = this.editingId();
    this.saving.set(true);
    const req$ = id !== null ? this.stageService.update(id, data) : this.stageService.create(data);
    req$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.toast.success(id !== null ? 'Internship updated successfully.' : 'Internship created successfully.');
        this.showForm.set(false); this.editingId.set(null); this.editingEtudiantId.set(null); this.stageForm.reset(); this.loadData();
      },
      error: (err: HttpErrorResponse) => this.formError.set(err.error?.message || 'Unable to save this internship.')
    });
  }

  viewDetails(stage: Stage): void { this.selectedStage.set(stage); this.showDetails.set(true); }
  closeDetails(): void { this.showDetails.set(false); this.selectedStage.set(null); }
}
