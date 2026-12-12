import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { forkJoin, finalize } from 'rxjs';

import { EtudiantService } from '../../../core/services/etudiant.service';
import { EnseignantService } from '../../../core/services/enseignant.service';
import { ToastService } from '../../../core/services/toast.service';
import { Etudiant, AffectationRequest } from '../../../core/models/etudiant.model';
import { Enseignant } from '../../../core/models/enseignant.model';

@Component({
  selector: 'app-affectations',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './affectations.component.html',
  styleUrl: './affectations.component.scss'
})
export class AffectationsComponent implements OnInit {

  private readonly etudiantService = inject(EtudiantService);
  private readonly enseignantService = inject(EnseignantService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly etudiants = signal<Etudiant[]>([]);
  readonly enseignants = signal<Enseignant[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly searchTerm = signal('');
  readonly selectedFilter = signal('TOUS');
  readonly formError = signal('');
  readonly showForm = signal(false);
  readonly selectedEtudiant = signal<Etudiant | null>(null);

  readonly affectationForm = this.fb.group({
    enseignantId: this.fb.control<number | null>(null, [Validators.required, Validators.min(1)])
  });

  readonly totalStudents    = computed(() => this.etudiants().length);
  readonly assignedStudents = computed(() => this.etudiants().filter(e => e.encadrantId != null).length);
  readonly unassignedStudents = computed(() => this.etudiants().filter(e => e.encadrantId == null).length);
  readonly assignmentRate   = computed(() => {
    const t = this.totalStudents();
    return t === 0 ? 0 : Math.round(this.assignedStudents() / t * 100);
  });

  readonly filteredEtudiants = computed(() => {
    const term   = this.searchTerm().trim().toLowerCase();
    const filter = this.selectedFilter();
    return this.etudiants().filter(e => {
      const text = `${e.nom} ${e.prenom} ${e.email} ${e.numeroEtudiant} ${e.filiere} ${e.encadrantNom ?? ''} ${e.encadrantPrenom ?? ''}`.toLowerCase();
      const matchesSearch = text.includes(term);
      const matchesFilter = filter === 'TOUS'
        || (filter === 'AFFECTES' && e.encadrantId != null)
        || (filter === 'NON_AFFECTES' && e.encadrantId == null);
      return matchesSearch && matchesFilter;
    });
  });

  ngOnInit(): void { this.loadData(); }

  loadData(): void {
    if (this.loading()) return;
    this.loading.set(true);
    forkJoin({ etudiants: this.etudiantService.findAll(), enseignants: this.enseignantService.findAll() })
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => { this.etudiants.set(data.etudiants); this.enseignants.set(data.enseignants); },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load assignments.')
      });
  }

  search(event: Event): void {
    this.searchTerm.set((event.target as HTMLInputElement).value);
  }

  filter(event: Event): void {
    this.selectedFilter.set((event.target as HTMLSelectElement).value);
  }

  studentCount(enseignantId: number): number {
    return this.etudiants().filter(e => e.encadrantId === enseignantId).length;
  }

  openAssignmentForm(etudiant: Etudiant): void {
    if (this.loading() || this.saving()) return;
    this.selectedEtudiant.set(etudiant);
    this.formError.set('');
    this.affectationForm.reset({ enseignantId: etudiant.encadrantId ?? null });
    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false);
    this.selectedEtudiant.set(null);
    this.formError.set('');
    this.affectationForm.reset({ enseignantId: null });
  }

  save(): void {
    if (this.saving()) return;
    this.formError.set('');
    const etudiant = this.selectedEtudiant();
    if (!etudiant) return;
    if (this.affectationForm.invalid) {
      this.affectationForm.markAllAsTouched();
      this.formError.set('Please select a teacher.');
      return;
    }
    const enseignantId = this.affectationForm.getRawValue().enseignantId;
    if (enseignantId === null) return;
    if (!this.enseignants().find(e => e.id === enseignantId)) {
      this.formError.set('The selected teacher was not found.'); return;
    }
    if (etudiant.encadrantId === enseignantId) {
      this.toast.info('The current assignment has been kept.');
      this.closeForm(); return;
    }
    const data: AffectationRequest = { enseignantId };
    this.saving.set(true);
    this.etudiantService.affecterEnseignant(etudiant.id, data)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.toast.success(etudiant.encadrantId != null ? 'Assignment updated successfully.' : 'Supervisor assigned successfully.');
          this.showForm.set(false);
          this.selectedEtudiant.set(null);
          this.affectationForm.reset({ enseignantId: null });
          this.loadData();
        },
        error: (err: HttpErrorResponse) =>
          this.formError.set(err.error?.message || 'Unable to save the assignment.')
      });
  }
}
