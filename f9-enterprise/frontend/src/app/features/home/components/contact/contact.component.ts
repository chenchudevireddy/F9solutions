import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ContactService } from '../../../../core/services/contact.service';
import { ServiceType, BudgetRange } from '../../../../core/models/contact.models';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, RouterLink],
  templateUrl: './contact.component.html',
  styleUrl: './contact.component.scss'
})
export class ContactComponent {
  private readonly fb = inject(FormBuilder);
  private readonly contactService = inject(ContactService);

  submitted = signal(false);
  submitError = signal<string | null>(null);
  isSubmitting = signal(false);

  form: FormGroup = this.fb.group({
    name: ['', [Validators.required, Validators.minLength(2)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    company: [''],
    service: ['', Validators.required],
    budget: ['', Validators.required],
    message: ['', [Validators.required, Validators.minLength(20)]]
  });

  services: { value: ServiceType; label: string }[] = [
    { value: 'WEB_DEVELOPMENT', label: 'Web Development' },
    { value: 'MOBILE_DEVELOPMENT', label: 'Mobile Development' },
    { value: 'UI_UX_DESIGN', label: 'UI/UX Design' },
    { value: 'CLOUD_DEVOPS', label: 'Cloud & DevOps' },
    { value: 'CYBERSECURITY', label: 'Cybersecurity' },
    { value: 'DIGITAL_STRATEGY', label: 'Digital Strategy' },
    { value: 'OTHER', label: 'Other / Not sure yet' }
  ];

  budgets: { value: BudgetRange; label: string }[] = [
    { value: 'UNDER_5K', label: 'Under $5,000' },
    { value: 'RANGE_5K_15K', label: '$5,000 – $15,000' },
    { value: 'RANGE_15K_50K', label: '$15,000 – $50,000' },
    { value: 'RANGE_50K_100K', label: '$50,000 – $100,000' },
    { value: 'OVER_100K', label: 'Over $100,000' },
    { value: 'DISCUSS', label: 'Let\'s discuss' }
  ];

  infoItems = [
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>`,
      title: '24-Hour Response',
      desc: 'We reply to every inquiry within one business day, with a preliminary scope and architecture proposal.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>`,
      title: 'Dedicated Team',
      desc: 'Your project gets a dedicated team of 2–8 engineers matched to your technology stack and industry.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>`,
      title: 'NDA-Protected',
      desc: 'All engagements are protected by mutual NDA. Your IP, source code, and business data are yours.'
    },
    {
      icon: `<svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/></svg>`,
      title: 'Fixed-Price or T&M',
      desc: 'We offer both fixed-price and time-and-materials engagements based on your risk tolerance and scope clarity.'
    }
  ];

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.isSubmitting.set(true);
    this.submitError.set(null);

    this.contactService.submitInquiry(this.form.value).subscribe({
      next: () => {
        this.submitted.set(true);
        this.isSubmitting.set(false);
        this.form.reset();
      },
      error: err => {
        this.submitError.set(
          err?.error?.message ?? 'Something went wrong. Please try again or email us directly.'
        );
        this.isSubmitting.set(false);
      }
    });
  }

  resetForm(): void {
    this.submitted.set(false);
    this.submitError.set(null);
  }

  hasError(field: string): boolean {
    const ctrl = this.form.get(field);
    return !!(ctrl?.invalid && ctrl?.touched);
  }
}
