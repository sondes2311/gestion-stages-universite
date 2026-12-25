import { Component, inject } from '@angular/core';
import { NgClass } from '@angular/common';
import { ToastService, Toast } from '../../core/services/toast.service';

@Component({
  selector: 'app-toast',
  standalone: true,
  imports: [NgClass],
  templateUrl: './toast.component.html',
  styleUrl: './toast.component.scss'
})
export class ToastComponent {

  readonly toastService = inject(ToastService);

  readonly toasts = this.toastService.toasts;

  iconFor(type: Toast['type']): string {
    switch (type) {
      case 'success': return 'bi-check-circle-fill';
      case 'error':   return 'bi-x-circle-fill';
      case 'warning': return 'bi-exclamation-triangle-fill';
      case 'info':    return 'bi-info-circle-fill';
    }
  }

  dismiss(id: number): void {
    this.toastService.remove(id);
  }

  trackById(_: number, toast: Toast): number {
    return toast.id;
  }
}
