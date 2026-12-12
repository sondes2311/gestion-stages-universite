import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { EntrepriseService } from '../../../core/services/entreprise.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { Entreprise, EntrepriseRequest } from '../../../core/models/entreprise.model';

@Component({
  selector: 'app-entreprises',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './entreprises.component.html',
  styleUrl: './entreprises.component.scss'
})
export class EntreprisesComponent implements OnInit {

  private readonly entrepriseService = inject(EntrepriseService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(FormBuilder);

  readonly entreprises = signal<Entreprise[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly searchTerm = signal('');
  readonly formError = signal('');
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);

  readonly imagePreview = signal<string | null>(null);
  readonly selectedImage = signal<string | null>(null);
  readonly imageError = signal('');
  readonly loadingImage = signal(false);
  private imageReadVersion = 0;

  readonly entrepriseForm = this.fb.nonNullable.group({
    nom:     ['', [Validators.required, Validators.maxLength(255)]],
    adresse: ['', [Validators.required, Validators.maxLength(255)]],
    secteur: ['', [Validators.required, Validators.maxLength(255)]]
  });

  readonly filteredEntreprises = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    return this.entreprises().filter(e =>
      `${e.nom} ${e.adresse} ${e.secteur}`.toLowerCase().includes(term)
    );
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered companies

  readonly totalItems = computed(() =>
    this.filteredEntreprises().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Companies displayed on the current page

  readonly paginatedEntreprises = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.filteredEntreprises().slice(start, start + this.pageSize());
  });

  // First displayed company

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed company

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

  ngOnInit(): void { this.loadCompanies(); }

  loadCompanies(): void {
    if (this.loading()) return;
    this.loading.set(true);
    this.entrepriseService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.entreprises.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load companies.')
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

  private resetImage(image: string | null = null): void {
    this.imageReadVersion++;
    this.imagePreview.set(image);
    this.selectedImage.set(null);
    this.imageError.set('');
    this.loadingImage.set(false);
  }

  onImageSelected(event: Event): void {
    if (this.saving()) return;
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const version = ++this.imageReadVersion;
    this.imageError.set('');
    this.loadingImage.set(false);
    if (!['image/png','image/jpeg','image/webp'].includes(file.type)) {
      this.imageError.set('Allowed formats: PNG, JPG and WEBP.');
      input.value = ''; return;
    }
    if (file.size > 1024 * 1024) {
      this.imageError.set('Image must not exceed 1 MB.');
      input.value = ''; return;
    }
    this.loadingImage.set(true);
    const reader = new FileReader();
    reader.onload = () => {
      if (version !== this.imageReadVersion) return;
      const b64 = reader.result as string;
      this.selectedImage.set(b64);
      this.imagePreview.set(b64);
      this.loadingImage.set(false);
    };
    reader.onerror = () => {
      if (version !== this.imageReadVersion) return;
      this.imageError.set('Unable to read the image.');
      this.loadingImage.set(false);
    };
    reader.readAsDataURL(file);
    input.value = '';
  }

  openCreateForm(): void {
    if (this.saving() || this.loading()) return;
    this.editingId.set(null);
    this.formError.set('');
    this.resetImage();
    this.entrepriseForm.reset({ nom: '', adresse: '', secteur: '' });
    this.showForm.set(true);
  }

  openEditForm(entreprise: Entreprise): void {
    if (this.saving() || this.loading()) return;
    this.editingId.set(entreprise.id);
    this.formError.set('');
    this.entrepriseForm.reset({
      nom: entreprise.nom ?? '', adresse: entreprise.adresse ?? '', secteur: entreprise.secteur ?? ''
    });
    this.resetImage(entreprise.image ?? null);
    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false);
    this.editingId.set(null);
    this.formError.set('');
    this.resetImage();
    this.entrepriseForm.reset();
  }

  save(): void {
    if (this.saving() || this.loadingImage()) return;
    this.formError.set('');
    if (this.imageError()) return;
    const c = this.entrepriseForm.controls;
    c.nom.setValue(c.nom.value.trim());
    c.adresse.setValue(c.adresse.value.trim());
    c.secteur.setValue(c.secteur.value.trim());
    if (this.entrepriseForm.invalid) {
      this.entrepriseForm.markAllAsTouched();
      this.formError.set('Please fill in all required fields correctly.');
      return;
    }
    const data: EntrepriseRequest = this.entrepriseForm.getRawValue();
    const image = this.selectedImage();
    if (image !== null) data.image = image;
    const id = this.editingId();
    this.saving.set(true);
    const req$ = id !== null
      ? this.entrepriseService.update(id, data)
      : this.entrepriseService.create(data);
    req$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.toast.success(id !== null ? 'Company updated successfully.' : 'Company added successfully.');
        this.showForm.set(false);
        this.editingId.set(null);
        this.entrepriseForm.reset();
        this.resetImage();
        this.loadCompanies();
      },
      error: (err: HttpErrorResponse) =>
        this.formError.set(err.error?.message || 'Unable to save this company.')
    });
  }

  async delete(entreprise: Entreprise): Promise<void> {
    if (this.saving() || this.loading()) return;
    const ok = await this.confirm.confirm(`Delete ${entreprise.nom}?`);
    if (!ok) return;
    this.saving.set(true);
    this.entrepriseService.delete(entreprise.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Company deleted successfully.'); this.loadCompanies(); },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to delete this company.')
      });
  }
}
