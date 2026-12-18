import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PortfolioService } from '../../../../core/services/portfolio.service';
import { Testimonial } from '../../../../core/models/portfolio.models';

@Component({
  selector: 'app-testimonials',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './testimonials.component.html',
  styleUrl: './testimonials.component.scss'
})
export class TestimonialsComponent implements OnInit {
  private readonly portfolioService = inject(PortfolioService);

  testimonials = signal<Testimonial[]>([]);
  isLoading = signal(true);

  get averageRating(): number {
    const list = this.testimonials();
    if (!list.length) return 5.0;
    return list.reduce((acc, t) => acc + t.rating, 0) / list.length;
  }

  get ratingCounts(): { stars: number; count: number; pct: number }[] {
    const list = this.testimonials();
    return [5, 4, 3, 2, 1].map(stars => {
      const count = list.filter(t => t.rating === stars).length;
      return { stars, count, pct: list.length ? (count / list.length) * 100 : 0 };
    });
  }

  ngOnInit(): void {
    this.portfolioService.getFeaturedTestimonials().subscribe({
      next: list => {
        this.testimonials.set(list);
        this.isLoading.set(false);
      },
      error: () => {
        this.testimonials.set(this.mockTestimonials);
        this.isLoading.set(false);
      }
    });
  }

  getStars(rating: number): boolean[] {
    return Array.from({ length: 5 }, (_, i) => i < rating);
  }

  mockTestimonials: Testimonial[] = [
    {
      id: 1,
      clientName: 'Sarah Chen',
      clientTitle: 'CTO',
      clientCompany: 'FinVault Technologies',
      content: 'F9 Solutions delivered a banking platform serving half a million users on time and under budget. Their Spring Boot microservices architecture has scaled flawlessly. The OAuth2 SSO integration alone saved us three months of internal development.',
      rating: 5,
      featured: true,
      approved: true,
      createdAt: '2024-02-15'
    },
    {
      id: 2,
      clientName: 'Marcus Williams',
      clientTitle: 'VP Engineering',
      clientCompany: 'CloudOps Inc.',
      content: 'What sets F9 apart is their deep DevOps culture. They didn\'t just write code — they set up our entire Kubernetes infrastructure, monitoring stack, and CI/CD pipelines. We went from weekly deploys to 20+ per day.',
      rating: 5,
      featured: true,
      approved: true,
      createdAt: '2023-10-20'
    },
    {
      id: 3,
      clientName: 'Dr. Priya Nair',
      clientTitle: 'Head of Digital Health',
      clientCompany: 'MediCore Systems',
      content: 'The MediTrack mobile app handles HIPAA-compliant records for 50,000+ patients. F9\'s Angular and Flutter expertise is world-class. They treated our patients\' data with the same care we do.',
      rating: 5,
      featured: true,
      approved: true,
      createdAt: '2024-03-10'
    },
    {
      id: 4,
      clientName: 'James O\'Brien',
      clientTitle: 'CEO',
      clientCompany: 'TradeHub Global',
      content: 'We were doubtful that any firm could replace our legacy ERP with a modern B2B marketplace in under 12 months. F9 not only delivered — they exceeded every KPI. Their senior engineers are phenomenal communicators.',
      rating: 5,
      featured: true,
      approved: true,
      createdAt: '2023-12-05'
    },
    {
      id: 5,
      clientName: 'Elena Kovac',
      clientTitle: 'Director of Security',
      clientCompany: 'SecureBase Corp',
      content: 'The identity platform F9 built for us handles authentication for 200+ SaaS applications. MFA, risk-based auth, session management — all rock-solid. Zero security incidents in 18 months of production.',
      rating: 5,
      featured: true,
      approved: true,
      createdAt: '2024-01-22'
    },
    {
      id: 6,
      clientName: 'Tom Nakamura',
      clientTitle: 'Lead Architect',
      clientCompany: 'RetailEdge Systems',
      content: 'Our peak traffic during Black Friday was 10x normal load. The platform didn\'t flinch. F9\'s horizontal scaling design and AWS infrastructure work was exactly what an enterprise retailer needs.',
      rating: 4,
      featured: true,
      approved: true,
      createdAt: '2023-07-30'
    }
  ];
}
