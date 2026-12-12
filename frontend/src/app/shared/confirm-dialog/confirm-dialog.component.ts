import { Component, inject } from '@angular/core';
import { ConfirmService } from '../../core/services/confirm.service';

@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  templateUrl: './confirm-dialog.component.html',
  styleUrl: './confirm-dialog.component.scss'
})
export class ConfirmDialogComponent {

  readonly confirmService = inject(ConfirmService);

  readonly state = this.confirmService.state;

  confirm(): void  { this.confirmService.answer(true); }
  cancel(): void   { this.confirmService.answer(false); }
}
