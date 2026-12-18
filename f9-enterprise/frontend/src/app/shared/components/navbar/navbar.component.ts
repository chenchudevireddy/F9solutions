import { Component, OnInit, OnDestroy, inject, HostListener, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../../core/services/auth.service';
import { User } from '../../../core/models/auth.models';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, CommonModule],
  templateUrl: './navbar.component.html',
  styleUrl: './navbar.component.scss'
})
export class NavbarComponent implements OnInit, OnDestroy {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private sub!: Subscription;

  currentUser: User | null = null;
  isScrolled = signal(false);
  mobileMenuOpen = signal(false);
  userDropdownOpen = signal(false);

  navLinks = [
    { label: 'Home', path: '/', fragment: undefined },
    { label: 'Services', path: '/', fragment: 'services' },
    { label: 'About', path: '/', fragment: 'about' },
    { label: 'Portfolio', path: '/', fragment: 'portfolio' },
    { label: 'Testimonials', path: '/', fragment: 'testimonials' },
    { label: 'Contact', path: '/', fragment: 'contact' },
  ];

  @HostListener('window:scroll')
  onScroll(): void {
    this.isScrolled.set(window.scrollY > 20);
  }

  ngOnInit(): void {
    this.sub = this.authService.currentUser$.subscribe(user => {
      this.currentUser = user;
    });
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  scrollTo(fragment: string | undefined): void {
    if (!fragment) return;
    const el = document.getElementById(fragment);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth' });
    }
    this.mobileMenuOpen.set(false);
  }

  toggleMobileMenu(): void {
    this.mobileMenuOpen.update(v => !v);
    this.userDropdownOpen.set(false);
  }

  toggleUserDropdown(): void {
    this.userDropdownOpen.update(v => !v);
  }

  closeDropdown(): void {
    this.userDropdownOpen.set(false);
  }

  logout(): void {
    this.authService.logout().subscribe(() => {
      this.router.navigate(['/']);
    });
    this.closeDropdown();
    this.mobileMenuOpen.set(false);
  }

  getInitials(user: User): string {
    return `${user.firstName[0]}${user.lastName[0]}`.toUpperCase();
  }

  get isAdmin(): boolean {
    return this.currentUser?.role === 'ADMIN';
  }
}
