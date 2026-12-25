import {
  Component,
  inject,
  computed,
  output
} from '@angular/core';

import { AuthService } from '../../core/services/auth.service';
import {
  NotificationBellComponent
} from '../../shared/components/notification-bell/notification-bell.component';
@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [    NotificationBellComponent
],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent {

  private readonly authService = inject(AuthService);

  readonly utilisateur = this.authService.utilisateur;

  readonly toggleMenu = output<void>();

  readonly fullName = computed(() => {

    const user = this.utilisateur();

    return user
      ? `${user.prenom} ${user.nom}`
      : '';
  });

  readonly roleLabel = computed(() => {

    switch (this.utilisateur()?.role) {

      case 'ADMIN':
        return 'Administrator';

      case 'ENSEIGNANT':
        return 'Teacher';

      case 'ETUDIANT':
        return 'Student';

      default:
        return '';
    }
  });

  readonly initials = computed(() => {

    const user = this.utilisateur();

    if (!user) {
      return '';
    }

    return (
      user.prenom.charAt(0) +
      user.nom.charAt(0)
    ).toUpperCase();
  });

  onToggleMenu(): void {

    this.toggleMenu.emit();
  }
}
