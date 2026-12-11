import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, getAuthErrorMessage } from '../../core/services/auth.service';

@Component({
  selector: 'app-auth-page',
  imports: [ReactiveFormsModule],
  template: `
    <main class="auth-page">
      <section class="auth-card">
        <div class="brand">clair<span>.</span></div>
        <p class="eyebrow">ESPACE FINANCIER PERSONNEL</p>
        <h1>{{ registering() ? 'Créer votre compte' : 'Ravi de vous revoir.' }}</h1>
        <p class="subtitle">
          {{
            registering()
              ? 'Votre compte crée un espace privé pour vos données.'
              : 'Connectez-vous pour retrouver votre espace.'
          }}
        </p>
        @if (error()) {
          <div class="error" role="alert">{{ error() }}</div>
        }
        <form [formGroup]="form" (ngSubmit)="submit()" novalidate>
          <label for="username">Nom d’utilisateur</label>
          <input id="username" formControlName="nomUtilisateur" autocomplete="username" />
          @if (form.controls.nomUtilisateur.invalid && form.controls.nomUtilisateur.touched) {
            <small>3 à 50 caractères : lettres, chiffres, point, tiret ou _.</small>
          }
          <label for="password">Mot de passe</label>
          <input
            id="password"
            type="password"
            formControlName="motDePasse"
            [attr.autocomplete]="registering() ? 'new-password' : 'current-password'"
          />
          @if (
            registering() && form.controls.motDePasse.invalid && form.controls.motDePasse.touched
          ) {
            <small>Le mot de passe doit contenir au moins 8 caractères.</small>
          }
          <button type="submit" [disabled]="submitting()">
            {{ submitting() ? 'Patientez…' : registering() ? 'Créer mon compte' : 'Se connecter' }}
          </button>
        </form>
        <button class="mode-switch" type="button" (click)="toggleMode()">
          {{
            registering()
              ? 'Vous avez déjà un compte ? Se connecter'
              : 'Pas encore de compte ? Créer un compte'
          }}
        </button>
      </section>
    </main>
  `,
  styles: `
    :host {
      display: block;
      min-height: 100vh;
    }
    .auth-page {
      min-height: 100vh;
      display: grid;
      place-items: center;
      padding: 24px;
      background: #f6f8f6;
    }
    .auth-card {
      width: min(100%, 430px);
      padding: 42px;
      border: 1px solid #e7ece9;
      border-radius: 22px;
      background: white;
      box-shadow: 0 20px 60px #193c3510;
    }
    .brand {
      display: inline-block;
      color: #173c35;
      font-size: 30px;
      font-weight: 750;
      text-decoration: none;
    }
    .brand span {
      color: #6ca27a;
    }
    .eyebrow {
      margin: 30px 0 10px;
      color: #74907f;
      font-size: 10px;
      font-weight: 700;
      letter-spacing: 1px;
    }
    h1 {
      margin: 0;
      color: #263b31;
      font-size: 28px;
    }
    .subtitle {
      margin: 10px 0 24px;
      color: #87948d;
      font-size: 14px;
      line-height: 1.5;
    }
    form {
      display: grid;
      gap: 10px;
    }
    label {
      margin-top: 8px;
      color: #42564b;
      font-size: 12px;
      font-weight: 650;
    }
    input {
      min-height: 44px;
      padding: 10px 12px;
      border: 1px solid #dfe7e2;
      border-radius: 9px;
      color: #263b31;
    }
    small {
      color: #ad5747;
      font-size: 11px;
    }
    form button {
      min-height: 46px;
      margin-top: 10px;
      border: 0;
      border-radius: 9px;
      background: #173c35;
      color: white;
      font-weight: 650;
      cursor: pointer;
    }
    form button:disabled {
      opacity: 0.6;
      cursor: wait;
    }
    .mode-switch {
      width: 100%;
      margin-top: 20px;
      border: 0;
      background: none;
      color: #4d8062;
      font-size: 12px;
      cursor: pointer;
    }
    .error {
      margin: 14px 0;
      padding: 11px;
      border-radius: 8px;
      background: #fff0ed;
      color: #a64d40;
      font-size: 12px;
    }
    @media (max-width: 480px) {
      .auth-card {
        padding: 28px 22px;
      }
    }
  `,
})
export class AuthPageComponent {
  private readonly auth = inject(AuthService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly router = inject(Router);

  protected readonly registering = signal(false);
  protected readonly submitting = signal(false);
  protected readonly error = signal('');
  protected readonly form = this.formBuilder.group({
    nomUtilisateur: [
      '',
      [
        Validators.required,
        Validators.minLength(3),
        Validators.maxLength(50),
        Validators.pattern(/^[a-zA-Z0-9._-]+$/),
      ],
    ],
    motDePasse: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected toggleMode(): void {
    this.registering.update((value) => !value);
    this.error.set('');
  }

  protected submit(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) return;
    const nomUtilisateur = this.form.controls.nomUtilisateur.value?.trim() ?? '';
    const motDePasse = this.form.controls.motDePasse.value ?? '';
    this.submitting.set(true);
    this.error.set('');
    const request = this.registering()
      ? this.auth.register({ nomUtilisateur, motDePasse })
      : this.auth.login({ nomUtilisateur, motDePasse });
    request.subscribe({
      next: () => {
        this.submitting.set(false);
        void this.router.navigate(['/dashboard']);
      },
      error: (error: unknown) => {
        this.submitting.set(false);
        this.error.set(getAuthErrorMessage(error));
      },
    });
  }
}
