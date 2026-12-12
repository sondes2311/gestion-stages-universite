import { Injectable, signal } from '@angular/core';

export interface ConfirmState {
  message: string;
  resolve: (confirmed: boolean) => void;
}

@Injectable({ providedIn: 'root' })
export class ConfirmService {

  readonly state = signal<ConfirmState | null>(null);

  confirm(message: string): Promise<boolean> {
    return new Promise<boolean>(resolve => {
      this.state.set({ message, resolve });
    });
  }

  answer(confirmed: boolean): void {
    const current = this.state();
    if (!current) return;
    this.state.set(null);
    current.resolve(confirmed);
  }
}
