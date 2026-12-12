import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { ToastService } from '../../../core/services/toast.service';
import { Stage } from '../../../core/models/stage.model';

@Component({
  selector: 'app-student-progress',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './avancement.component.html',
  styleUrl: './avancement.component.scss'
})
export class StudentProgressComponent implements OnInit {

  private readonly stageService = inject(StageService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly internship = signal<Stage | null>(null);
  readonly loading = signal(false);
  readonly saving = signal(false);

  readonly progressForm = this.fb.nonNullable.group({
    pourcentage: [0, [Validators.required, Validators.min(0), Validators.max(100)]]
  });

  readonly canEdit = computed(() => {
    const s = this.internship();
    return s !== null && s.statut !== 'VALIDE' && s.statut !== 'ABANDONNE';
  });

  ngOnInit(): void { this.loadInternship(); }

  loadInternship(): void {
    if (this.loading() || this.saving()) return;
    this.loading.set(true);
    this.stageService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          const stage = data[0] ?? null;
          this.internship.set(stage);
          this.progressForm.reset({ pourcentage: stage?.pourcentageAvancement ?? 0 });
        },
        error: (err: HttpErrorResponse) => {
          this.internship.set(null);
          this.toast.error(err.error?.message || 'Unable to load your internship.');
        }
      });
  }

  resetProgress(): void {
    this.progressForm.reset({ pourcentage: this.internship()?.pourcentageAvancement ?? 0 });
  }

  save(): void {
    const stage = this.internship();
    if (!stage || !this.canEdit() || this.saving() || this.loading()) return;
    if (this.progressForm.invalid) {
      this.progressForm.markAllAsTouched();
      this.toast.warning('Please enter a percentage between 0 and 100.');
      return;
    }
    const progress = this.progressForm.getRawValue().pourcentage;
    if (!Number.isInteger(progress) || progress < 0 || progress > 100) {
      this.toast.warning('Percentage must be a whole number between 0 and 100.');
      return;
    }
    this.saving.set(true);
    this.stageService.declarerAvancement(stage.id, { pourcentage: progress })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: updated => {
          this.internship.set(updated);
          this.progressForm.reset({ pourcentage: updated.pourcentageAvancement });
          this.toast.success('Progress saved successfully.');
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to save progress.')
      });
  }
}
