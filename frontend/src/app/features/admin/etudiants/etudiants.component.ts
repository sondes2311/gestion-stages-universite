import {
  Component,
  OnInit,
  inject,
  signal,
  computed
} from '@angular/core';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { EtudiantService } from '../../../core/services/etudiant.service';
import { ToastService } from '../../../core/services/toast.service';

import {
  Etudiant,
  EtudiantRequest
} from '../../../core/models/etudiant.model';

@Component({
  selector: 'app-etudiants',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './etudiants.component.html',
  styleUrl: './etudiants.component.scss'
})
export class EtudiantsComponent implements OnInit {

  // Services

  private readonly etudiantService = inject(EtudiantService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);


  // Component states

  readonly etudiants = signal<Etudiant[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly searchTerm = signal('');
  readonly formError = signal('');
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);


  // Pagination states

  readonly currentPage = signal(1);
  readonly pageSize = signal(5);

  readonly pageSizeOptions = [5, 10, 20, 50];


  // Student form

  readonly etudiantForm = this.fb.nonNullable.group({

    nom: ['', Validators.required],

    prenom: ['', Validators.required],

    email: [
      '',
      [Validators.required, Validators.email]
    ],

    numeroEtudiant: ['', Validators.required],

    filiere: ['', Validators.required],

    motDePasse: [
      '',
      [
        Validators.minLength(8),
        Validators.maxLength(72)
      ]
    ]

  });


  // =========================================
  // SEARCH
  // =========================================

  readonly filteredEtudiants = computed(() => {

    const term = this.searchTerm()
      .trim()
      .toLowerCase();

    return this.etudiants().filter(student =>

      `${student.nom}
       ${student.prenom}
       ${student.email}
       ${student.numeroEtudiant}
       ${student.filiere}`
        .toLowerCase()
        .includes(term)

    );

  });


  // =========================================
  // PAGINATION
  // =========================================

  // Total number of filtered students

  readonly totalItems = computed(() =>
    this.filteredEtudiants().length
  );


  // Total number of pages

  readonly totalPages = computed(() =>

    Math.max(
      1,
      Math.ceil(this.totalItems() / this.pageSize())
    )

  );


  // Current valid page

  readonly activePage = computed(() =>

    Math.max(
      1,
      Math.min(this.currentPage(), this.totalPages())
    )

  );


  // Students displayed on the current page

  readonly paginatedEtudiants = computed(() => {

    const start =
      (this.activePage() - 1) * this.pageSize();

    const end = start + this.pageSize();

    return this.filteredEtudiants().slice(start, end);

  });


  // First displayed student

  readonly startIndex = computed(() =>

    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1

  );


  // Last displayed student

  readonly endIndex = computed(() =>

    Math.min(
      this.activePage() * this.pageSize(),
      this.totalItems()
    )

  );


  // Visible page numbers

  readonly visiblePages = computed(() => {

    const total = this.totalPages();
    const current = this.activePage();

    const start = Math.max(
      1,
      Math.min(current - 2, total - 4)
    );

    const end = Math.min(total, start + 4);

    return Array.from(
      { length: end - start + 1 },
      (_, index) => start + index
    );

  });


  // =========================================
  // INITIALIZATION
  // =========================================

  ngOnInit(): void {

    this.loadStudents();

  }


  // =========================================
  // LOAD STUDENTS
  // =========================================

  loadStudents(): void {

    if (this.loading()) return;

    this.loading.set(true);

    this.etudiantService.findAll()

      .pipe(
        finalize(() => this.loading.set(false))
      )

      .subscribe({

        next: data => {

          this.etudiants.set(data);

          // Keep the current page valid
          this.currentPage.set(
            Math.min(
              this.currentPage(),
              this.totalPages()
            )
          );

        },

        error: (err: HttpErrorResponse) => {

          this.toast.error(
            err.error?.message ||
            'Unable to load students.'
          );

        }

      });

  }


  // =========================================
  // SEARCH METHOD
  // =========================================

  search(event: Event): void {

    this.searchTerm.set(
      (event.target as HTMLInputElement).value
    );

    // Reset pagination after searching

    this.currentPage.set(1);

  }


  // =========================================
  // PAGINATION METHODS
  // =========================================

  // Navigate to a specific page

  goToPage(page: number): void {

    if (
      !Number.isInteger(page) ||
      page < 1 ||
      page > this.totalPages()
    ) {
      return;
    }

    this.currentPage.set(page);

  }


  // Navigate to the first page

  firstPage(): void {

    this.goToPage(1);

  }


  // Navigate to the previous page

  previousPage(): void {

    this.goToPage(this.activePage() - 1);

  }


  // Navigate to the next page

  nextPage(): void {

    this.goToPage(this.activePage() + 1);

  }


  // Navigate to the last page

  lastPage(): void {

    this.goToPage(this.totalPages());

  }


  // Change the number of students per page

  changePageSize(event: Event): void {

    const size = Number(
      (event.target as HTMLSelectElement).value
    );

    if (!this.pageSizeOptions.includes(size)) {
      return;
    }

    this.pageSize.set(size);

    this.currentPage.set(1);

  }


  // =========================================
  // CREATE STUDENT
  // =========================================

  openCreateForm(): void {

    this.editingId.set(null);

    this.formError.set('');

    this.etudiantForm.reset();

    this.etudiantForm.controls.motDePasse
      .setValidators([

        Validators.required,

        Validators.minLength(8),

        Validators.maxLength(72)

      ]);

    this.etudiantForm.controls.motDePasse
      .updateValueAndValidity();

    this.showForm.set(true);

  }


  // =========================================
  // EDIT STUDENT
  // =========================================

  openEditForm(etudiant: Etudiant): void {

    this.editingId.set(etudiant.id);

    this.formError.set('');

    this.etudiantForm.reset({

      nom: etudiant.nom,

      prenom: etudiant.prenom,

      email: etudiant.email,

      numeroEtudiant: etudiant.numeroEtudiant,

      filiere: etudiant.filiere,

      motDePasse: ''

    });

    this.etudiantForm.controls.motDePasse
      .setValidators([

        Validators.minLength(8),

        Validators.maxLength(72)

      ]);

    this.etudiantForm.controls.motDePasse
      .updateValueAndValidity();

    this.showForm.set(true);

  }


  // =========================================
  // CLOSE FORM
  // =========================================

  closeForm(): void {

    if (this.saving()) return;

    this.showForm.set(false);

    this.editingId.set(null);

    this.formError.set('');

    this.etudiantForm.reset();

  }


  // =========================================
  // SAVE STUDENT
  // =========================================

  save(): void {

    if (this.saving()) return;

    this.formError.set('');

    if (this.etudiantForm.invalid) {

      this.etudiantForm.markAllAsTouched();

      return;

    }

    const form = this.etudiantForm.getRawValue();

    const data: EtudiantRequest = {

      nom: form.nom.trim(),

      prenom: form.prenom.trim(),

      email: form.email.trim(),

      numeroEtudiant: form.numeroEtudiant.trim(),

      filiere: form.filiere.trim()

    };

    if (form.motDePasse) {

      data.motDePasse = form.motDePasse;

    }

    const id = this.editingId();

    this.saving.set(true);

    const req$ = id !== null

      ? this.etudiantService.update(id, data)

      : this.etudiantService.create(data);

    req$

      .pipe(
        finalize(() => this.saving.set(false))
      )

      .subscribe({

        next: () => {

          this.toast.success(

            id !== null

              ? 'Student updated successfully.'

              : 'Student added successfully.'

          );

          this.showForm.set(false);

          this.editingId.set(null);

          this.etudiantForm.reset();

          this.loadStudents();

        },

        error: (err: HttpErrorResponse) => {

          this.formError.set(

            err.error?.message ||

            'Unable to save this student.'

          );

        }

      });

  }


  // =========================================
  // ACTIVATE / DEACTIVATE STUDENT
  // =========================================

  toggleActive(etudiant: Etudiant): void {

    if (this.saving() || this.loading()) return;

    const newStatus = !etudiant.actif;

    this.saving.set(true);

    const req$ = newStatus

      ? this.etudiantService.activate(etudiant.id)

      : this.etudiantService.deactivate(etudiant.id);

    req$

      .pipe(
        finalize(() => this.saving.set(false))
      )

      .subscribe({

        next: () => {

          // Update student status locally

          this.etudiants.update(students =>

            students.map(student =>

              student.id === etudiant.id

                ? {
                    ...student,
                    actif: newStatus
                  }

                : student

            )

          );

          // Display success message

          this.toast.success(

            newStatus

              ? 'Student account activated successfully.'

              : 'Student account deactivated successfully.'

          );

        },

        error: (err: HttpErrorResponse) => {

          this.toast.error(

            err.error?.message ||

            (
              newStatus

                ? 'Unable to activate this account.'

                : 'Unable to deactivate this account.'
            )

          );

        }

      });

  }

}
