import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { getApiErrorMessage } from '../services/finance-api.service';

@Component({
  selector: 'app-main-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss',
})
export class MainLayoutComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly todayLabel = new Intl.DateTimeFormat('fr-TN', {
    dateStyle: 'full',
  }).format(new Date());
  protected readonly currentUser = this.auth.currentUser;
  protected readonly logoutError = signal('');

  protected logout(): void {
    this.logoutError.set('');
    this.auth.logout().subscribe({
      next: () => void this.router.navigate(['/auth']),
      error: (error: unknown) =>
        this.logoutError.set(getApiErrorMessage(error, 'La déconnexion a échoué.')),
    });
  }
}
