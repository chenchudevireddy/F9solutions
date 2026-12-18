import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

interface Service {
  icon: string;
  title: string;
  description: string;
  features: string[];
  color: string;
}

@Component({
  selector: 'app-services-section',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './services-section.component.html',
  styleUrl: './services-section.component.scss'
})
export class ServicesSectionComponent {
  services: Service[] = [
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>`,
      title: 'Web Development',
      description: 'Enterprise Angular 17 frontends with Spring Boot microservices. Performance-first, SEO-ready, with CI/CD pipelines baked in from day one.',
      features: ['Angular 17 / React 18', 'Spring Boot 3 / NestJS', 'REST & GraphQL APIs', 'Microservices architecture'],
      color: '#6C3CE1'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="5" y="2" width="14" height="20" rx="2" ry="2"/><line x1="12" y1="18" x2="12.01" y2="18"/></svg>`,
      title: 'Mobile Development',
      description: 'Cross-platform mobile apps with React Native and Flutter. Native performance, offline-first architecture, push notifications, and app store delivery.',
      features: ['React Native / Flutter', 'iOS & Android', 'Offline-first PWA', 'BLE & hardware integration'],
      color: '#7C3AED'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M8 14s1.5 2 4 2 4-2 4-2"/><line x1="9" y1="9" x2="9.01" y2="9"/><line x1="15" y1="9" x2="15.01" y2="9"/></svg>`,
      title: 'UI/UX Design',
      description: 'Pixel-perfect enterprise design systems. From Figma wireframes to production components — accessible, responsive, and built to convert.',
      features: ['Figma design systems', 'WCAG 2.1 AA accessibility', 'Design-to-code handoff', 'User testing & research'],
      color: '#9333EA'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M17.5 19H9a7 7 0 1 1 6.71-9h1.79a4.5 4.5 0 1 1 0 9z"/></svg>`,
      title: 'Cloud & DevOps',
      description: 'AWS/GCP multi-region deployments with zero-downtime releases. Kubernetes orchestration, Terraform IaC, and 24/7 monitoring.',
      features: ['AWS / GCP / Azure', 'Kubernetes & Docker', 'Terraform & Ansible', '99.9% uptime SLA'],
      color: '#A855F7'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>`,
      title: 'Cybersecurity',
      description: 'Penetration testing, OAuth2/OIDC hardening, JWT best practices, rate limiting, encryption at rest and in transit. SOC 2 compliant.',
      features: ['OAuth2 & OpenID Connect', 'Pen testing & audits', 'Zero-trust architecture', 'GDPR / SOC 2 compliance'],
      color: '#C026D3'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>`,
      title: 'Digital Strategy',
      description: 'Technology roadmaps, platform audits, CTO-as-a-service, and digital transformation consulting for enterprises scaling from startup to IPO.',
      features: ['CTO as a Service', 'Platform architecture audits', 'Technology roadmapping', 'Team scaling & mentorship'],
      color: '#7C3AED'
    }
  ];
}
