import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-about',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './about.component.html',
  styleUrl: './about.component.scss'
})
export class AboutComponent {
  skills = [
    { name: 'Angular / React', level: 97 },
    { name: 'Spring Boot / Node.js', level: 95 },
    { name: 'AWS / GCP Cloud', level: 90 },
    { name: 'Mobile (React Native / Flutter)', level: 85 },
    { name: 'DevOps & CI/CD', level: 92 },
    { name: 'Cybersecurity & Auth', level: 88 }
  ];

  values = [
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/></svg>`,
      title: 'Excellence First',
      desc: 'We hold ourselves to the same standard as the world\'s best engineering organizations.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>`,
      title: 'People-Centric',
      desc: 'Long-term relationships with clients and engineers are the foundation of everything we build.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>`,
      title: 'Security by Design',
      desc: 'From JWT hardening to SOC 2, every system ships with enterprise-grade security built in.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/></svg>`,
      title: 'Continuous Growth',
      desc: '20% of engineer time is invested in R&D, keeping our stack at the forefront of the industry.'
    }
  ];

  milestones = [
    { year: '2012', title: 'Founded', desc: 'F9 Solutions launched as a web consultancy in New York with a team of 4.' },
    { year: '2015', title: '50 clients', desc: 'Expanded to full-stack development, surpassed 50 enterprise clients.' },
    { year: '2017', title: 'Cloud-native pivot', desc: 'Adopted microservices and Kubernetes. First $1M ARR platform delivered.' },
    { year: '2019', title: 'Global team', desc: 'Grew to 30+ engineers across 15 countries. Opened London and Singapore offices.' },
    { year: '2021', title: 'Security focus', desc: 'Launched cybersecurity practice. First SOC 2 Type II certified client delivery.' },
    { year: '2024', title: 'AI-powered', desc: 'Integrated LLM-driven development workflows. 50+ engineers, 25 countries, 250+ projects.' }
  ];
}
