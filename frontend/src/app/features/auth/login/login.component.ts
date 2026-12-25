import { Component, inject, signal } from '@angular/core';

import {
  ReactiveFormsModule,
  FormBuilder,
  Validators
} from '@angular/forms';

import { Router } from '@angular/router';

import { HttpErrorResponse } from '@angular/common/http';

import { finalize } from 'rxjs';

import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    ReactiveFormsModule
  ],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {

  private readonly fb = inject(FormBuilder);

  private readonly authService = inject(AuthService);

  private readonly router = inject(Router);

  readonly loading = signal(false);

  readonly errorMessage = signal('');

  readonly showPassword = signal(false);


  readonly loginForm = this.fb.nonNullable.group({

    email: [
      '',
      [
        Validators.required,
        Validators.email
      ]
    ],

    password: [
      '',
      Validators.required
    ]
  });


  // Show or hide password
  togglePassword(): void {

    this.showPassword.update(value => !value);
  }


  // Authentication
  onSubmit(): void {

    if (this.loading()) {
      return;
    }

    this.errorMessage.set('');

    if (this.loginForm.invalid) {

      this.loginForm.markAllAsTouched();

      return;
    }

    this.loading.set(true);

    this.authService
      .login(this.loginForm.getRawValue())
      .pipe(
        finalize(() => this.loading.set(false))
      )
      .subscribe({

        next: response => {

          switch (response.utilisateur.role) {

            case 'ADMIN':

              this.router.navigate(['/admin/dashboard']);

              break;

            case 'ENSEIGNANT':

              this.router.navigate(['/enseignant/dashboard']);

              break;

            case 'ETUDIANT':

              this.router.navigate(['/etudiant/dashboard']);

              break;

            default:

              this.authService.logout();

              this.errorMessage.set(
                'Unknown user role.'
              );
          }
        },

        error: (error: HttpErrorResponse) => {

          if (error.status === 401) {

            this.errorMessage.set(
              'Invalid email or password.'
            );

          } else if (error.status === 0) {

            this.errorMessage.set(
              'Unable to reach the server.'
            );

          } else {

            this.errorMessage.set(
              error.error?.message ||
              'An error occurred.'
            );
          }
        }
      });
  }
}
