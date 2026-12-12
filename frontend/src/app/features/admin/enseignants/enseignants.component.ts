import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';
import { EnseignantService } from '../../../core/services/enseignant.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { Enseignant, EnseignantRequest } from '../../../core/models/enseignant.model';
import { Etudiant } from '../../../core/models/etudiant.model';

@Component({
  selector: 'app-enseignants',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './enseignants.component.html',
  styleUrl: './enseignants.component.scss'
})
export class EnseignantsComponent implements OnInit {

  private readonly enseignantService = inject(EnseignantService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(FormBuilder);

  readonly enseignants = signal<Enseignant[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly searchTerm = signal('');
  readonly formError = signal('');
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);

  readonly showEtudiants = signal(false);
  readonly selectedEnseignant = signal<Enseignant | null>(null);
  readonly etudiantsAffectes = signal<Etudiant[]>([]);
  readonly loadingEtudiants = signal(false);
  readonly etudiantsError = signal('');

  readonly enseignantForm = this.fb.nonNullable.group({
    nom:        ['', Validators.required],
    prenom:     ['', Validators.required],
    email:      ['', [Validators.required, Validators.email]],
    departement:['', Validators.required],
    motDePasse: ['', [Validators.minLength(8), Validators.maxLength(72)]]
  });

  readonly filteredEnseignants = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    return this.enseignants().filter(e =>
      `${e.nom} ${e.prenom} ${e.email} ${e.departement ?? ''}`
        .toLowerCase().includes(term)
    );
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered teachers

  readonly totalItems = computed(() =>
    this.filteredEnseignants().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Teachers displayed on the current page

  readonly paginatedEnseignants = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredEnseignants().slice(start, start + this.pageSize());
  });

  // First displayed teacher

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed teacher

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

  ngOnInit(): void { this.loadTeachers(); }

  loadTeachers(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.enseignantService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.enseignants.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load teachers.')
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

  openCreateForm(): void {
    if (this.saving()) return;
    this.editingId.set(null);
    this.formError.set('');
    const pwd = this.enseignantForm.controls.motDePasse;
    pwd.setValidators([Validators.required, Validators.minLength(8), Validators.maxLength(72)]);
    this.enseignantForm.reset({ nom: '', prenom: '', email: '', departement: '', motDePasse: '' });
    pwd.updateValueAndValidity();
    this.showForm.set(true);
  }

  openEditForm(enseignant: Enseignant): void {
    if (this.saving()) return;
    this.editingId.set(enseignant.id);
    this.formError.set('');
    const pwd = this.enseignantForm.controls.motDePasse;
    pwd.setValidators([Validators.minLength(8), Validators.maxLength(72)]);
    this.enseignantForm.reset({
      nom: enseignant.nom ?? '', prenom: enseignant.prenom ?? '',
      email: enseignant.email ?? '', departement: enseignant.departement ?? '', motDePasse: ''
    });
    pwd.updateValueAndValidity();
    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false);
    this.editingId.set(null);
    this.formError.set('');
    this.enseignantForm.reset();
  }

  save(): void {
    if (this.saving()) return;
    this.formError.set('');
    const controls = this.enseignantForm.controls;
    controls.nom.setValue(controls.nom.value.trim());
    controls.prenom.setValue(controls.prenom.value.trim());
    controls.email.setValue(controls.email.value.trim());
    controls.departement.setValue(controls.departement.value.trim());

    if (this.enseignantForm.invalid) {
      this.enseignantForm.markAllAsTouched();
      const errors: string[] = [];
      if (controls.nom.invalid)         errors.push('Last name is required.');
      if (controls.prenom.invalid)      errors.push('First name is required.');
      if (controls.email.invalid)
        errors.push(controls.email.hasError('required') ? 'Email is required.' : 'Email is invalid.');
      if (controls.departement.invalid) errors.push('Department is required.');
      if (controls.motDePasse.invalid)
        errors.push(controls.motDePasse.hasError('required')
          ? 'Password is required.'
          : 'Password must be between 8 and 72 characters.');
      this.formError.set(errors.join(' '));
      return;
    }

    const form = this.enseignantForm.getRawValue();
    const data: EnseignantRequest = {
      nom: form.nom, prenom: form.prenom,
      email: form.email, departement: form.departement
    };
    if (form.motDePasse) data.motDePasse = form.motDePasse;

    const id = this.editingId();
    this.saving.set(true);
    const req$ = id !== null
      ? this.enseignantService.update(id, data)
      : this.enseignantService.create(data);

    req$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.toast.success(id !== null ? 'Teacher updated successfully.' : 'Teacher added successfully.');
        this.showForm.set(false);
        this.editingId.set(null);
        this.enseignantForm.reset();
        this.loadTeachers();
      },
      error: (err: HttpErrorResponse) =>
        this.formError.set(err.error?.message || 'Unable to save this teacher.')
    });
  }

  viewStudents(enseignant: Enseignant): void {
    if (this.loadingEtudiants()) return;
    this.selectedEnseignant.set(enseignant);
    this.etudiantsAffectes.set([]);
    this.etudiantsError.set('');
    this.showEtudiants.set(true);
    this.loadingEtudiants.set(true);
    this.enseignantService.getEtudiants(enseignant.id)
      .pipe(finalize(() => this.loadingEtudiants.set(false)))
      .subscribe({
        next: data => this.etudiantsAffectes.set(data),
        error: (err: HttpErrorResponse) =>
          this.etudiantsError.set(err.error?.message || 'Unable to load assigned students.')
      });
  }

  closeStudents(): void {
    if (this.loadingEtudiants()) return;
    this.showEtudiants.set(false);
    this.selectedEnseignant.set(null);
    this.etudiantsAffectes.set([]);
    this.etudiantsError.set('');
  }

  async toggleActive(enseignant: Enseignant): Promise<void> {
    if (this.saving()) return;
    const label = enseignant.actif ? 'Désactiver' : 'Réactiver';
    const action = enseignant.actif ? 'désactiver' : 'réactiver';
    const ok = await this.confirm.confirm(
      `${label} le compte de ${enseignant.prenom} ${enseignant.nom} ?`
    );
    if (!ok) return;
    this.saving.set(true);
    const req$ = enseignant.actif
      ? this.enseignantService.deactivate(enseignant.id)
      : this.enseignantService.activate(enseignant.id);
    req$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.toast.success(
          enseignant.actif
            ? 'Compte enseignant désactivé.'
            : 'Compte enseignant réactivé.'
        );
        this.loadTeachers();
      },
      error: (err: HttpErrorResponse) =>
        this.toast.error(err.error?.message || `Impossible de ${action} ce compte.`)
    });
  }
}
