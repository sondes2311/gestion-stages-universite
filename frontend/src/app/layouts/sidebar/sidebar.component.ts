import { Component, inject, computed } from '@angular/core';

import {
  Router,
  RouterLink,
  RouterLinkActive
} from '@angular/router';

import { AuthService } from '../../core/services/auth.service';
import { Role } from '../../core/models/role.model';

interface MenuItem {
  label: string;
  icon: string;
  route: string;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [
    RouterLink,
    RouterLinkActive
  ],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss'
})
export class SidebarComponent {

  private readonly authService = inject(AuthService);

  private readonly router = inject(Router);

  readonly role = this.authService.role;

  private readonly menus: Record<Role, MenuItem[]> = {

    ADMIN: [
      {
        label: 'Dashboard',
        icon: 'bi-speedometer2',
        route: '/admin/dashboard'
      },
      {
        label: 'Students',
        icon: 'bi-people',
        route: '/admin/etudiants'
      },
      {
        label: 'Teachers',
        icon: 'bi-person-video3',
        route: '/admin/enseignants'
      },
      {
        label: 'Companies',
        icon: 'bi-buildings',
        route: '/admin/entreprises'
      },
      {
        label: 'Internships',
        icon: 'bi-briefcase',
        route: '/admin/stages'
      },
      {
        label: 'Assignments',
        icon: 'bi-person-check',
        route: '/admin/affectations'
      }
    ],

    ENSEIGNANT: [
      {
        label: 'Dashboard',
        icon: 'bi-speedometer2',
        route: '/enseignant/dashboard'
      },
      {
        label: 'Supervised Internships',
        icon: 'bi-briefcase',
        route: '/enseignant/stages'
      },
      {
        label: 'Meetings',
        icon: 'bi-calendar-event',
        route: '/enseignant/reunions'
      },
      {
        label: 'Observations',
        icon: 'bi-chat-left-text',
        route: '/enseignant/observations'
      }
    ],

    ETUDIANT: [
      {
        label: 'Dashboard',
        icon: 'bi-speedometer2',
        route: '/etudiant/dashboard'
      },
      {
        label: 'My Internship',
        icon: 'bi-briefcase',
        route: '/etudiant/mon-stage'
      },
      {
        label: 'Progress',
        icon: 'bi-bar-chart',
        route: '/etudiant/avancement'
      },
      {
        label: 'Deliverables',
        icon: 'bi-file-earmark-text',
        route: '/etudiant/livrables'
      },
      {
        label: 'Meetings',
        icon: 'bi-calendar-event',
        route: '/etudiant/reunions'
      },
      {
        label: 'Observations',
        icon: 'bi-chat-left-text',
        route: '/etudiant/observations'
      }
    ]
  };

  readonly menuItems = computed(() => {

    const role = this.role();

    return role ? this.menus[role] : [];

  });

  logout(): void {

    this.authService.logout();

    this.router.navigate(['/login']);
  }
}
