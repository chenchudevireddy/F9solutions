import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup } from '@angular/forms';
import { ContactService } from '../../../../core/services/contact.service';
import {
  ContactResponse,
  InquiryStatus,
  Priority,
  UpdateInquiry
} from '../../../../core/models/contact.models';
import { PagedResponse } from '../../../../core/models/portfolio.models';

@Component({
  selector: 'app-inquiries',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './inquiries.component.html',
  styleUrl: './inquiries.component.scss'
})
export class InquiriesComponent implements OnInit {
  private readonly contactService = inject(ContactService);
  private readonly fb = inject(FormBuilder);

  inquiries = signal<ContactResponse[]>([]);
  total = signal(0);
  currentPage = signal(0);
  pageSize = signal(20);
  isLoading = signal(true);
  activeStatus = signal<InquiryStatus | 'ALL'>('ALL');
  expandedId = signal<number | null>(null);
  deleteConfirmId = signal<number | null>(null);
  searchQuery = signal('');

  statusTabs: { value: InquiryStatus | 'ALL'; label: string }[] = [
    { value: 'ALL', label: 'All' },
    { value: 'NEW', label: 'New' },
    { value: 'IN_REVIEW', label: 'In Review' },
    { value: 'RESPONDED', label: 'Responded' },
    { value: 'CLOSED', label: 'Closed' }
  ];

  get filteredInquiries(): ContactResponse[] {
    const q = this.searchQuery().toLowerCase();
    if (!q) return this.inquiries();
    return this.inquiries().filter(i =>
      i.name.toLowerCase().includes(q) ||
      i.email.toLowerCase().includes(q) ||
      (i.company ?? '').toLowerCase().includes(q)
    );
  }

  get totalPages(): number {
    return Math.ceil(this.total() / this.pageSize());
  }

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.isLoading.set(true);
    const status = this.activeStatus() === 'ALL' ? undefined : this.activeStatus();
    this.contactService.getInquiries(this.currentPage(), this.pageSize(), status).subscribe({
      next: res => {
        this.inquiries.set(res.content);
        this.total.set(res.totalElements);
        this.isLoading.set(false);
      },
      error: () => {
        this.inquiries.set(this.mockInquiries);
        this.total.set(this.mockInquiries.length);
        this.isLoading.set(false);
      }
    });
  }

  setStatus(status: InquiryStatus | 'ALL'): void {
    this.activeStatus.set(status);
    this.currentPage.set(0);
    this.load();
  }

  toggleExpand(id: number): void {
    this.expandedId.update(curr => curr === id ? null : id);
  }

  updateInquiry(id: number, dto: UpdateInquiry): void {
    this.contactService.updateInquiry(id, dto).subscribe({
      next: updated => {
        this.inquiries.update(list =>
          list.map(i => i.id === id ? { ...i, ...updated } : i)
        );
      }
    });
  }

  confirmDelete(id: number): void {
    this.deleteConfirmId.set(id);
  }

  cancelDelete(): void {
    this.deleteConfirmId.set(null);
  }

  doDelete(id: number): void {
    this.contactService.deleteInquiry(id).subscribe({
      next: () => {
        this.inquiries.update(list => list.filter(i => i.id !== id));
        this.deleteConfirmId.set(null);
      }
    });
  }

  statusBadgeClass(status: InquiryStatus): string {
    const map: Record<InquiryStatus, string> = {
      NEW: 'badge--blue',
      IN_REVIEW: 'badge--yellow',
      RESPONDED: 'badge--green',
      CLOSED: 'badge--gray'
    };
    return map[status];
  }

  priorityBadgeClass(priority: Priority): string {
    const map: Record<Priority, string> = {
      URGENT: 'badge--red',
      HIGH: 'badge--orange',
      NORMAL: 'badge--blue',
      LOW: 'badge--gray'
    };
    return map[priority];
  }

  formatDate(d: string): string {
    return new Date(d).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
  }

  formatServiceLabel(service: string): string {
    return service.replace(/_/g, ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase());
  }

  formatBudgetLabel(budget: string): string {
    const map: Record<string, string> = {
      UNDER_5K: '< $5K',
      RANGE_5K_15K: '$5K–15K',
      RANGE_15K_50K: '$15K–50K',
      RANGE_50K_100K: '$50K–100K',
      OVER_100K: '$100K+',
      DISCUSS: 'Discuss'
    };
    return map[budget] ?? budget;
  }

  mockInquiries: ContactResponse[] = [
    { id: 1, name: 'Sarah Chen', email: 'sarah@finvault.io', phone: '+1 555 100 2000', company: 'FinVault Technologies', service: 'WEB_DEVELOPMENT', budget: 'OVER_100K', message: 'We need a full-stack enterprise banking platform with real-time transaction processing, fraud detection, and a customer portal. Our current system is failing under load. Looking for a team that can deliver end-to-end.', status: 'NEW', priority: 'URGENT', createdAt: new Date(Date.now() - 3600000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 2, name: 'Marcus Williams', email: 'marcus@cloudops.com', phone: '+1 555 200 3001', company: 'CloudOps Inc.', service: 'CLOUD_DEVOPS', budget: 'RANGE_50K_100K', message: 'We\'re looking to migrate our entire infrastructure from bare-metal to Kubernetes on AWS. We have about 30 services. Need DevOps expertise with Terraform and Helm.', status: 'IN_REVIEW', priority: 'HIGH', createdAt: new Date(Date.now() - 86400000).toISOString(), updatedAt: new Date().toISOString() },
    { id: 3, name: 'Dr. Priya Nair', email: 'priya@medicore.health', company: 'MediCore Systems', service: 'MOBILE_DEVELOPMENT', budget: 'RANGE_15K_50K', message: 'Cross-platform healthcare app for patient records, telemedicine, and prescription management. Must be HIPAA compliant. iOS and Android required.', status: 'RESPONDED', priority: 'NORMAL', createdAt: new Date(Date.now() - 172800000).toISOString(), updatedAt: new Date().toISOString(), adminNotes: 'Sent initial proposal on 03/10. Awaiting feedback.' },
    { id: 4, name: 'James O\'Brien', email: 'james@tradehub.global', company: 'TradeHub Global', service: 'WEB_DEVELOPMENT', budget: 'OVER_100K', message: 'Modernize our legacy ERP system into a cloud-native B2B marketplace. We have 500+ active buyers and sellers. Need excellent Angular/React frontend and Spring Boot backend.', status: 'CLOSED', priority: 'NORMAL', createdAt: new Date(Date.now() - 432000000).toISOString(), updatedAt: new Date().toISOString(), adminNotes: 'Project kicked off. Contract signed 01/15.' },
    { id: 5, name: 'Elena Kovac', email: 'elena@securebase.com', company: 'SecureBase Corp', service: 'CYBERSECURITY', budget: 'RANGE_50K_100K', message: 'Need a full OAuth2/OIDC identity platform with MFA, risk scoring, and SSO for 200+ internal SaaS applications. Must be SOC 2 Type II compliant.', status: 'NEW', priority: 'HIGH', createdAt: new Date(Date.now() - 7200000).toISOString(), updatedAt: new Date().toISOString() },
  ];
}
