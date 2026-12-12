import {
  Component,
  OnInit,
  inject,
  signal,
  computed
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { finalize, switchMap, of } from 'rxjs';

import { StageService } from '../../../core/services/stage.service';
import { ReunionService } from '../../../core/services/reunion.service';

import { Stage } from '../../../core/models/stage.model';
import { Reunion } from '../../../core/models/reunion.model';

@Component({
  selector: 'app-student-meetings',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './reunions.component.html',
  styleUrl: './reunions.component.scss'
})
export class StudentMeetingsComponent implements OnInit {

  private readonly stageService = inject(StageService);
  private readonly meetingService = inject(ReunionService);

  readonly internship = signal<Stage | null>(null);
  readonly meetings = signal<Reunion[]>([]);

  readonly loading = signal(false);
  readonly errorMessage = signal('');

  readonly selectedFilter = signal('TOUS');

  readonly upcomingMeetings = computed(() =>
    this.meetings().filter(
      meeting => this.isUpcoming(meeting)
    )
  );

  readonly pastMeetings = computed(() =>
    this.meetings().filter(
      meeting => !this.isUpcoming(meeting)
    )
  );

  readonly filteredMeetings = computed(() => {

    const filter = this.selectedFilter();

    return [...this.meetings()]
      .filter(meeting =>
        filter === 'TOUS' ||
        (filter === 'UPCOMING' && this.isUpcoming(meeting)) ||
        (filter === 'PAST' && !this.isUpcoming(meeting))
      )
      .sort((a, b) =>
        new Date(b.dateHeure).getTime() -
        new Date(a.dateHeure).getTime()
      );
  });

  // =========================================
  // PAGINATION
  // =========================================

  // Pagination states

  readonly currentPage     = signal(1);
  readonly pageSize        = signal(5);
  readonly pageSizeOptions = [5, 10, 20, 50];

  // Total number of filtered meetings

  readonly totalItems = computed(() =>
    this.filteredMeetings().length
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
    return this.filteredMeetings().slice(start, start + this.pageSize());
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

  ngOnInit(): void {
    this.loadMeetings();
  }

  // Load student's meetings
  loadMeetings(): void {

    if (this.loading()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.stageService.findAll()
      .pipe(
        switchMap(stages => {

          const stage = stages[0] ?? null;

          this.internship.set(stage);

          return stage
            ? this.meetingService.findByStageId(stage.id)
            : of([] as Reunion[]);
        }),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: data => {
          this.meetings.set(data);
          this.currentPage.set(1);
        },
        error: (error: HttpErrorResponse) => {

          this.meetings.set([]);

          this.errorMessage.set(
            error.error?.message ||
            'Unable to load meetings.'
          );
        }
      });
  }

  // Check whether a meeting is upcoming
  isUpcoming(meeting: Reunion): boolean {
    return new Date(meeting.dateHeure).getTime() > Date.now();
  }

  // Filter meetings
  filterMeetings(event: Event): void {

    const select = event.target as HTMLSelectElement;

    this.selectedFilter.set(select.value);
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
}
