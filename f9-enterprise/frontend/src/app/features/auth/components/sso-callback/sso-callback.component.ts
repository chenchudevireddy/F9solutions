import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-sso-callback',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './sso-callback.component.html',
  styleUrl: './sso-callback.component.scss'
})
export class SsoCallbackComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly authService = inject(AuthService);

  status = signal<'loading' | 'success' | 'error'>('loading');
  errorMessage = signal('');

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const token = params.get('token');
    const refreshToken = params.get('refreshToken');

    if (!token || !refreshToken) {
      this.status.set('error');
      this.errorMessage.set('Invalid OAuth2 callback: missing tokens.');
      return;
    }

    this.authService.handleOAuthCallback(token, refreshToken).subscribe({
      next: user => {
        this.status.set('success');
        setTimeout(() => {
          if (user.role === 'ADMIN') {
            this.router.navigate(['/admin/dashboard']);
          } else {
            this.router.navigate(['/']);
          }
        }, 800);
      },
      error: err => {
        this.status.set('error');
        this.errorMessage.set(
          err?.error?.message ?? 'Authentication failed. Please try again.'
        );
      }
    });
  }

  goToLogin(): void {
    this.router.navigate(['/auth/login'], { queryParams: { error: 'true' } });
  }
}
