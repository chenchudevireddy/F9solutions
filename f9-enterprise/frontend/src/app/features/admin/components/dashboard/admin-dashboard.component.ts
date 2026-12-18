import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../../core/services/auth.service';
import { ContactService } from '../../../../core/services/contact.service';
import { InquiryStats, ContactResponse } from '../../../../core/models/contact.models';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.component.scss'
})
export class AdminDashboardComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly contactService = inject(ContactService);

  currentUser = this.authService.getStoredUser();
  stats = signal<InquiryStats | null>(null);
  recentInquiries = signal<ContactResponse[]>([]);
  isLoading = signal(true);

  get statusChartData(): { label: string; value: number; color: string; pct: number }[] {
    const s = this.stats();
    if (!s) return [];
    const total = s.total || 1;
    return [
      { label: 'New', value: s.total - s.inReview - s.responded - s.closed, color: '#3b82f6', pct: 0 },
      { label: 'In Review', value: s.inReview, color: '#f59e0b', pct: 0 },
      { label: 'Responded', value: s.responded, color: '#22c55e', pct: 0 },
      { label: 'Closed', value: s.closed, color: '#6b7280', pct: 0 }
    ].map(item => ({ ...item, pct: Math.round((item.value / total) * 100) }));
  }

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.contactService.getStats().subscribe({
      next: s => {
        this.stats.set(s);
        this.isLoading.set(false);
      },
      error: () => {
        this.stats.set(this.mockStats);
        this.isLoading.set(false);
      }
    });

    this.contactService.getInquiries(0, 5).subscribe({
      next: res => this.recentInquiries.set(res.content),
      error: () => this.recentInquiries.set(this.mockInquiries)
    });
  }

  formatDate(dateStr: string): string {
    return new Date(dateStr).toLocaleDateString('en-US', {
      month: 'short', day: 'numeric'
    });
  }

  statusClass(status: string): string {
    const map: Record<string, string> = {
      NEW: 'badge--blue',
      IN_REVIEW: 'badge--yellow',
      RESPONDED: 'badge--green',
      CLOSED: 'badge--gray'
    };
    return map[status] ?? 'badge--gray';
  }

  get greeting(): string {
    const h = new Date().getHours();
    if (h < 12) return 'Good morning';
    if (h < 18) return 'Good afternoon';
    return 'Good evening';
  }

  mockStats: InquiryStats = {
    total: 48, newToday: 3, newThisWeek: 12,
    inReview: 11, responded: 20, closed: 14,
    byService: { WEB_DEVELOPMENT: 18, MOBILE_DEVELOPMENT: 10, CLOUD_DEVOPS: 8, CYBERSECURITY: 7, OTHER: 5 },
    byBudget: { RANGE_15K_50K: 15, RANGE_50K_100K: 12, OVER_100K: 10, RANGE_5K_15K: 8, DISCUSS: 3 }
  };

  mockInquiries: ContactResponse[] = [
    { id: 1, name: 'Sarah Chen', email: 'sarah@finvault.io', company: 'FinVault', service: 'WEB_DEVELOPMENT', budget: 'OVER_100K', message: '', status: 'NEW', priority: 'URGENT', createdAt: new Date(Date.now() - 3600000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 2, name: 'Marcus Williams', email: 'marcus@cloudops.com', company: 'CloudOps', service: 'CLOUD_DEVOPS', budget: 'RANGE_50K_100K', message: '', status: 'IN_REVIEW', priority: 'HIGH', createdAt: new Date(Date.now() - 86400000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 3, name: 'Dr. Priya Nair', email: 'priya@medicore.health', company: 'MediCore', service: 'MOBILE_DEVELOPMENT', budget: 'RANGE_15K_50K', message: '', status: 'RESPONDED', priority: 'NORMAL', createdAt: new Date(Date.now() - 172800000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 4, name: 'James O\'Brien', email: 'james@tradehub.global', company: 'TradeHub', service: 'WEB_DEVELOPMENT', budget: 'OVER_100K', message: '', status: 'CLOSED', priority: 'NORMAL', createdAt: new Date(Date.now() - 259200000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 5, name: 'Elena Kovac', email: 'elena@securebase.com', company: 'SecureBase', service: 'CYBERSECURITY', budget: 'RANGE_50K_100K', message: '', status: 'NEW', priority: 'HIGH', createdAt: new Date(Date.now() - 7200000).toISOString(), updatedAt: new Date().toISOString() },
  ];
}
