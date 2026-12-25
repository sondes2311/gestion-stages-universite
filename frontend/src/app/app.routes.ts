import { Routes } from '@angular/router';

// Authentication
import { LoginComponent } from './features/auth/login/login.component';

// Layout
import { MainLayoutComponent } from './layouts/main-layout/main-layout.component';

// Guards
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

// Admin components
import { DashboardComponent } from './features/admin/dashboard/dashboard.component';
import { EtudiantsComponent } from './features/admin/etudiants/etudiants.component';
import { EnseignantsComponent } from './features/admin/enseignants/enseignants.component';
import { EntreprisesComponent } from './features/admin/entreprises/entreprises.component';
import { StagesComponent } from './features/admin/stages/stages.component';
import { AffectationsComponent } from './features/admin/affectations/affectations.component';

// Teacher components
import { TeacherDashboardComponent } from './features/enseignant/dashboard/dashboard.component';
import { TeacherStagesComponent } from './features/enseignant/stages/stages.component';
import { TeacherMeetingsComponent } from './features/enseignant/reunions/reunions.component';
import { TeacherObservationsComponent } from './features/enseignant/observations/observations.component';

// Student components
import { StudentDashboardComponent } from './features/etudiant/dashboard/dashboard.component';
import { StudentInternshipComponent } from './features/etudiant/mon-stage/mon-stage.component';
import { StudentProgressComponent } from './features/etudiant/avancement/avancement.component';
import { StudentDeliverablesComponent } from './features/etudiant/livrables/livrables.component';
import { StudentMeetingsComponent } from './features/etudiant/reunions/reunions.component';
import { StudentObservationsComponent } from './features/etudiant/observations/observations.component';

export const routes: Routes = [

  // Default route
  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  // Authentication
  {
    path: 'login',
    component: LoginComponent
  },

  // Admin area
  {
    path: 'admin',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: {
      roles: ['ADMIN']
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: DashboardComponent
      },
      {
        path: 'etudiants',
        component: EtudiantsComponent
      },
      {
        path: 'enseignants',
        component: EnseignantsComponent
      },
      {
        path: 'entreprises',
        component: EntreprisesComponent
      },
      {
        path: 'stages',
        component: StagesComponent
      },
      {
        path: 'affectations',
        component: AffectationsComponent
      }
    ]
  },

  // Teacher area
  {
    path: 'enseignant',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: {
      roles: ['ENSEIGNANT']
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: TeacherDashboardComponent
      },
      {
        path: 'stages',
        component: TeacherStagesComponent
      },
      {
        path: 'reunions',
        component: TeacherMeetingsComponent
      },
      {
        path: 'observations',
        component: TeacherObservationsComponent
      }
    ]
  },

  // Student area
  {
    path: 'etudiant',
    component: MainLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: {
      roles: ['ETUDIANT']
    },
    children: [
      {
        path: '',
        redirectTo: 'dashboard',
        pathMatch: 'full'
      },
      {
        path: 'dashboard',
        component: StudentDashboardComponent
      },
      {
        path: 'mon-stage',
        component: StudentInternshipComponent
      },
      {
        path: 'avancement',
        component: StudentProgressComponent
      },
      {
        path: 'livrables',
        component: StudentDeliverablesComponent
      },
      {
        path: 'reunions',
        component: StudentMeetingsComponent
      },
      {
        path: 'observations',
        component: StudentObservationsComponent
      }
    ]
  },

  // Wildcard route
  {
    path: '**',
    redirectTo: 'login'
  }
];
