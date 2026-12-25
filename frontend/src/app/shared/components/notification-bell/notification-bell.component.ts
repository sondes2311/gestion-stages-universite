import {
  Component,
  OnInit,
  DestroyRef,
  HostListener,
  ElementRef,
  inject,
  signal,
  computed
} from '@angular/core';

import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

import { timer, finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import {
  NotificationService
} from '../../../core/services/notification.service';

import {
  Notification,
  TypeNotification
} from '../../../core/models/notification.model';

@Component({
  selector: 'app-notification-bell',
  standalone: true,
  imports: [DatePipe],
  templateUrl: './notification-bell.component.html',
  styleUrl: './notification-bell.component.scss'
})
export class NotificationBellComponent implements OnInit {

  private readonly notificationService =
    inject(NotificationService);

  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly elementRef = inject(ElementRef);

  // Data
  readonly notifications = signal<Notification[]>([]);

  // States
  readonly isOpen = signal(false);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly errorMessage = signal('');

  // Count unread notifications
  readonly unreadCount = computed(() =>
    this.notifications().filter(
      notification => !notification.lue
    ).length
  );

  ngOnInit(): void {

    // Refresh notifications every 30 seconds
    timer(0, 30000)
      .pipe(
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => {
        this.loadNotifications();
      });
  }

  // Load notifications
  loadNotifications(): void {

    if (this.loading() || this.saving()) {
      return;
    }

    this.loading.set(true);
    this.errorMessage.set('');

    this.notificationService.findAll()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.loading.set(false))
      )
      .subscribe({

        next: data => {

          this.notifications.set(data);
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Impossible de charger les notifications.'
          );
        }
      });
  }

  // Toggle notification panel
  togglePanel(): void {

    this.isOpen.update(value => !value);

    if (this.isOpen()) {
      this.loadNotifications();
    }
  }

  // Close notification panel
  closePanel(): void {
    this.isOpen.set(false);
  }

  // Close panel when clicking outside
  @HostListener('document:click', ['$event'])
  onOutsideClick(event: MouseEvent): void {

    if (
      this.isOpen() &&
      !this.elementRef.nativeElement.contains(event.target)
    ) {
      this.closePanel();
    }
  }

  // Close panel with Escape key
  @HostListener('document:keydown.escape')
  onEscape(): void {
    this.closePanel();
  }

  // Open notification
  openNotification(notification: Notification): void {

    if (this.saving() || this.loading()) {
      return;
    }

    if (notification.lue) {

      this.navigateToNotification(notification);
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');

    this.notificationService.markAsRead(notification.id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false))
      )
      .subscribe({

        next: updated => {

          this.notifications.update(items =>
            items.map(item =>
              item.id === updated.id
                ? updated
                : item
            )
          );

          this.navigateToNotification(updated);
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Impossible de lire cette notification.'
          );
        }
      });
  }

  // Mark all notifications as read
  markAllAsRead(): void {

    if (
      this.saving() ||
      this.loading() ||
      this.unreadCount() === 0
    ) {
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');

    this.notificationService.markAllAsRead()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false))
      )
      .subscribe({

        next: () => {

          this.notifications.update(items =>
            items.map(item => ({
              ...item,
              lue: true
            }))
          );
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Impossible de marquer les notifications comme lues.'
          );
        }
      });
  }

  // Delete one notification
  deleteNotification(id: number): void {

    if (this.saving() || this.loading()) {
      return;
    }

    this.saving.set(true);
    this.errorMessage.set('');

    this.notificationService.delete(id)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.saving.set(false))
      )
      .subscribe({

        next: () => {

          this.notifications.update(items =>
            items.filter(item => item.id !== id)
          );
        },

        error: (error: HttpErrorResponse) => {

          this.errorMessage.set(
            error.error?.message ||
            'Impossible de supprimer la notification.'
          );
        }
      });
  }

  // Navigate only to known application routes
  private navigateToNotification(
    notification: Notification
  ): void {

    const allowedRoutes = [
      '/etudiant/dashboard',
      '/etudiant/mon-stage',
      '/etudiant/avancement',
      '/etudiant/livrables',
      '/etudiant/reunions',
      '/etudiant/observations',
      '/enseignant/dashboard',
      '/enseignant/stages',
      '/enseignant/reunions',
      '/enseignant/observations'
    ];

    this.closePanel();

    if (
      notification.lien &&
      allowedRoutes.includes(notification.lien)
    ) {

      this.router.navigateByUrl(notification.lien);
    }
  }

  // Return notification icon
  getIcon(type: TypeNotification): string {

    switch (type) {

      case 'INTERNSHIP_CREATED':
        return 'bi-briefcase';

      case 'TEACHER_ASSIGNED':
        return 'bi-person-check';

      case 'STUDENT_ASSIGNED':
        return 'bi-person-plus';

      case 'PROGRESS_UPDATED':
        return 'bi-graph-up-arrow';

      case 'DELIVERABLE_ADDED':
        return 'bi-file-earmark-text';

      case 'MEETING_CREATED':
        return 'bi-calendar-event';

      case 'MEETING_DELETED':
        return 'bi-calendar-x';

      case 'OBSERVATION_ADDED':
        return 'bi-chat-left-text';

      case 'INTERNSHIP_VALIDATED':
        return 'bi-patch-check-fill';

      default:
        return 'bi-bell';
    }
  }

  // Return notification icon style
  getColorClass(type: TypeNotification): string {

    switch (type) {

      case 'INTERNSHIP_VALIDATED':
        return 'green';

      case 'MEETING_DELETED':
        return 'red';

      case 'OBSERVATION_ADDED':
      case 'DELIVERABLE_ADDED':
        return 'purple';

      case 'PROGRESS_UPDATED':
        return 'orange';

      default:
        return 'blue';
    }
  }
}
