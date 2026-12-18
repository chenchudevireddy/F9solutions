import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink, CommonModule],
  templateUrl: './footer.component.html',
  styleUrl: './footer.component.scss'
})
export class FooterComponent {
  currentYear = new Date().getFullYear();

  services = [
    { label: 'Web Development', fragment: 'services' },
    { label: 'Mobile Development', fragment: 'services' },
    { label: 'UI/UX Design', fragment: 'services' },
    { label: 'Cloud & DevOps', fragment: 'services' },
    { label: 'Cybersecurity', fragment: 'services' },
    { label: 'Digital Strategy', fragment: 'services' },
  ];

  company = [
    { label: 'About Us', fragment: 'about' },
    { label: 'Portfolio', fragment: 'portfolio' },
    { label: 'Testimonials', fragment: 'testimonials' },
    { label: 'Contact', fragment: 'contact' },
    { label: 'Sign In', path: '/auth/login' },
    { label: 'Get Access', path: '/auth/register' },
  ];

  scrollTo(fragment: string): void {
    const el = document.getElementById(fragment);
    if (el) el.scrollIntoView({ behavior: 'smooth' });
  }
}
