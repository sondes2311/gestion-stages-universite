import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { ReunionService } from '../../../core/services/reunion.service';
import { ToastService } from '../../../core/services/toast.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { Stage } from '../../../core/models/stage.model';
import { Reunion, ReunionRequest } from '../../../core/models/reunion.model';

@Component({
  selector: 'app-teacher-meetings',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './reunions.component.html',
  styleUrl: './reunions.component.scss'
})
export class TeacherMeetingsComponent implements OnInit {

  private readonly stageService  = inject(StageService);
  private readonly meetingService = inject(ReunionService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly fb = inject(FormBuilder);

  readonly internships = signal<Stage[]>([]);
  readonly meetings = signal<Reunion[]>([]);
  readonly selectedStageId = signal<number | null>(null);

  readonly loading = signal(false);
  readonly loadingMeetings = signal(false);
  readonly saving = signal(false);
  readonly showForm = signal(false);
  readonly formError = signal('');

  readonly meetingForm = this.fb.nonNullable.group({
    titre:    ['', [Validators.required, Validators.maxLength(255)]],
    dateHeure:['', Validators.required]
  });

  readonly selectedInternship = computed(() =>
    this.internships().find(i => i.id === this.selectedStageId()) ?? null
  );

  readonly upcomingMeetings = computed(() =>
    this.meetings().filter(m => new Date(m.dateHeure).getTime() > Date.now()).length
  );

  readonly pastMeetings = computed(() =>
    this.meetings().filter(m => new Date(m.dateHeure).getTime() <= Date.now()).length
  );

  readonly sortedMeetings = computed(() =>
    [...this.meetings()].sort((a, b) =>
      new Date(b.dateHeure).getTime() - new Date(a.dateHeure).getTime()
    )
  );

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of meetings

  readonly totalItems = computed(() =>
    this.sortedMeetings().length
  );

  // Total number of pages

  readonly totalPages = computed(() =>
    Math.max(1, Math.ceil(this.totalItems() / this.pageSize()))
  );

  // Current valid page

  readonly activePage = computed(() =>
    Math.max(1, Math.min(this.currentPage(), this.totalPages()))
  );

  // Meetings displayed on the current page

  readonly paginatedMeetings = computed(() => {
    const start = (this.activePage() - 1) * this.pageSize();
    return this.sortedMeetings().slice(start, start + this.pageSize());
  });

  // First displayed meeting

  readonly startIndex = computed(() =>
    this.totalItems() === 0
      ? 0
      : (this.activePage() - 1) * this.pageSize() + 1
  );

  // Last displayed meeting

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
    if (this.loading() || this.loadingMeetings() || this.saving()) return;
    this.loading.set(true);
    this.stageService.findAll()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          this.internships.set(data);
          const cur = this.selectedStageId();
          const sel = data.find(i => i.id === cur) ?? data[0];
          if (sel) { this.selectedStageId.set(sel.id); this.loadMeetings(sel.id); }
          else { this.selectedStageId.set(null); this.meetings.set([]); }
        },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to load internships.')
      });
  }

  selectInternship(event: Event): void {
    if (this.loadingMeetings() || this.saving()) return;
    const id = Number((event.target as HTMLSelectElement).value);
    this.meetings.set([]);
    if (!this.internships().some(i => i.id === id)) { this.selectedStageId.set(null); return; }
    this.selectedStageId.set(id);
    this.currentPage.set(1);
    this.loadMeetings(id);
  }

  loadMeetings(stageId: number): void {
    if (this.loadingMeetings()) return;
    this.loadingMeetings.set(true);
    this.meetingService.findByStageId(stageId)
      .pipe(finalize(() => this.loadingMeetings.set(false)))
      .subscribe({
        next: data => {
          this.meetings.set(data);
          this.currentPage.set(1);
        },
        error: (err: HttpErrorResponse) => {
          this.meetings.set([]);
          this.toast.error(err.error?.message || 'Unable to load meetings.');
        }
      });
  }

  isUpcoming(m: Reunion): boolean { return new Date(m.dateHeure).getTime() > Date.now(); }

  getMinimumDateTime(): string {
    const d = new Date();
    d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
    return d.toISOString().slice(0, 16);
  }

  openCreateForm(): void {
    if (this.selectedStageId() === null || this.saving() || this.loadingMeetings()) return;
    this.formError.set('');
    this.meetingForm.reset({ titre: '', dateHeure: '' });
    this.showForm.set(true);
  }

  closeForm(): void {
    if (this.saving()) return;
    this.showForm.set(false);
    this.formError.set('');
    this.meetingForm.reset();
  }

  save(): void {
    if (this.saving()) return;
    this.formError.set('');
    const stageId = this.selectedStageId();
    if (stageId === null) return;
    const c = this.meetingForm.controls;
    c.titre.setValue(c.titre.value.trim());
    if (this.meetingForm.invalid) { this.meetingForm.markAllAsTouched(); this.formError.set('Please fill in all required fields.'); return; }
    const form = this.meetingForm.getRawValue();
    const t = new Date(form.dateHeure).getTime();
    if (!Number.isFinite(t) || t <= Date.now()) { this.formError.set('The meeting date must be in the future.'); return; }
    const data: ReunionRequest = { titre: form.titre, dateHeure: form.dateHeure };
    this.saving.set(true);
    this.meetingService.create(stageId, data)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Meeting scheduled successfully.'); this.showForm.set(false); this.meetingForm.reset(); this.loadMeetings(stageId); },
        error: (err: HttpErrorResponse) =>
          this.formError.set(err.error?.message || 'Unable to schedule the meeting.')
      });
  }

  async deleteMeeting(meeting: Reunion): Promise<void> {
    if (this.saving() || this.loadingMeetings()) return;
    const stageId = this.selectedStageId();
    if (stageId === null) return;
    const ok = await this.confirm.confirm(`Delete the meeting "${meeting.titre}"?`);
    if (!ok) return;
    this.saving.set(true);
    this.meetingService.delete(meeting.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => { this.toast.success('Meeting deleted successfully.'); this.loadMeetings(stageId); },
        error: (err: HttpErrorResponse) =>
          this.toast.error(err.error?.message || 'Unable to delete the meeting.')
      });
  }
}
