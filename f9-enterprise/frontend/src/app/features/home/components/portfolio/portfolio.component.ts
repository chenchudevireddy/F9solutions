import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PortfolioService } from '../../../../core/services/portfolio.service';
import { Project, ProjectCategory } from '../../../../core/models/portfolio.models';

interface CategoryTab {
  value: ProjectCategory | 'ALL';
  label: string;
}

@Component({
  selector: 'app-portfolio',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './portfolio.component.html',
  styleUrl: './portfolio.component.scss'
})
export class PortfolioComponent implements OnInit {
  private readonly portfolioService = inject(PortfolioService);

  projects = signal<Project[]>([]);
  isLoading = signal(true);
  error = signal<string | null>(null);
  activeCategory = signal<ProjectCategory | 'ALL'>('ALL');

  categories: CategoryTab[] = [
    { value: 'ALL', label: 'All Projects' },
    { value: 'WEB', label: 'Web' },
    { value: 'MOBILE', label: 'Mobile' },
    { value: 'ENTERPRISE', label: 'Enterprise' },
    { value: 'CLOUD', label: 'Cloud' },
    { value: 'FINTECH', label: 'Fintech' },
  ];

  filteredProjects = computed(() => {
    const cat = this.activeCategory();
    if (cat === 'ALL') return this.projects();
    return this.projects().filter(p => p.category === cat);
  });

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(): void {
    this.isLoading.set(true);
    this.error.set(null);
    this.portfolioService.getProjects({ size: 12 }).subscribe({
      next: res => {
        this.projects.set(res.content);
        this.isLoading.set(false);
      },
      error: () => {
        // Fall back to mock data for demo
        this.projects.set(this.mockProjects);
        this.isLoading.set(false);
      }
    });
  }

  setCategory(cat: ProjectCategory | 'ALL'): void {
    this.activeCategory.set(cat);
  }

  getTechColor(tech: string): string {
    const colors: Record<string, string> = {
      'Angular': '#DD0031',
      'React': '#61DAFB',
      'Spring Boot': '#6DB33F',
      'Node.js': '#339933',
      'TypeScript': '#3178C6',
      'PostgreSQL': '#4169E1',
      'Docker': '#2496ED',
      'AWS': '#FF9900',
      'Kubernetes': '#326CE5',
      'Flutter': '#54C5F8',
    };
    return colors[tech] || '#6C3CE1';
  }

  mockProjects: Project[] = [
    {
      id: 1, title: 'FinVault Banking Platform', slug: 'finvault',
      shortDescription: 'Enterprise digital banking platform serving 500K+ users with real-time transaction processing and AI-driven fraud detection.',
      fullDescription: '', category: 'FINTECH',
      techStack: ['Angular', 'Spring Boot', 'PostgreSQL', 'AWS', 'Kubernetes'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: true,
      completedAt: '2024-01', createdAt: '2023-01-01', updatedAt: '2024-01-01'
    },
    {
      id: 2, title: 'CloudOps Dashboard', slug: 'cloudops',
      shortDescription: 'Multi-cloud infrastructure management platform with real-time metrics, auto-scaling controls, and incident response workflows.',
      fullDescription: '', category: 'CLOUD',
      techStack: ['React', 'Node.js', 'Docker', 'Kubernetes', 'AWS'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: true,
      completedAt: '2023-09', createdAt: '2022-06-01', updatedAt: '2023-09-01'
    },
    {
      id: 3, title: 'TradeHub Pro', slug: 'tradehub',
      shortDescription: 'B2B wholesale marketplace with ERP integration, dynamic pricing engine, and AI-powered inventory forecasting.',
      fullDescription: '', category: 'ENTERPRISE',
      techStack: ['Angular', 'Spring Boot', 'PostgreSQL', 'TypeScript'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: false,
      completedAt: '2023-11', createdAt: '2022-11-01', updatedAt: '2023-11-01'
    },
    {
      id: 4, title: 'MediTrack Mobile', slug: 'meditrack',
      shortDescription: 'Cross-platform healthcare app for patient record management, telemedicine, and medication tracking used by 50+ hospitals.',
      fullDescription: '', category: 'MOBILE',
      techStack: ['Flutter', 'Spring Boot', 'PostgreSQL', 'AWS'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: true,
      completedAt: '2024-02', createdAt: '2023-04-01', updatedAt: '2024-02-01'
    },
    {
      id: 5, title: 'SecureAuth Identity', slug: 'secureauth',
      shortDescription: 'Enterprise OAuth2/OIDC identity platform with MFA, risk-based authentication, and SSO for 200+ integrated applications.',
      fullDescription: '', category: 'ENTERPRISE',
      techStack: ['Spring Boot', 'Angular', 'PostgreSQL', 'Docker'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: false,
      completedAt: '2023-07', createdAt: '2022-08-01', updatedAt: '2023-07-01'
    },
    {
      id: 6, title: 'RetailEdge E-Commerce', slug: 'retailedge',
      shortDescription: 'High-performance e-commerce platform with AR product preview, real-time inventory, and omnichannel fulfillment for a Fortune 500 retailer.',
      fullDescription: '', category: 'WEB',
      techStack: ['Angular', 'Node.js', 'PostgreSQL', 'AWS', 'TypeScript'],
      imageUrls: [], thumbnailUrl: '',
      status: 'PUBLISHED', featured: false,
      completedAt: '2023-05', createdAt: '2022-05-01', updatedAt: '2023-05-01'
    }
  ];
}
