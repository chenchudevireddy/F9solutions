import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  Project,
  CreateProjectRequest,
  Testimonial,
  PagedResponse,
  ProjectFilter,
  ProjectCategory
} from '../models/portfolio.models';
import { ApiResponse } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class PortfolioService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/portfolio`;

  getProjects(filter?: ProjectFilter): Observable<PagedResponse<Project>> {
    let params = new HttpParams();
    if (filter) {
      if (filter.page !== undefined) params = params.set('page', filter.page.toString());
      if (filter.size !== undefined) params = params.set('size', filter.size.toString());
      if (filter.category) params = params.set('category', filter.category);
      if (filter.status) params = params.set('status', filter.status);
      if (filter.featured !== undefined) params = params.set('featured', filter.featured.toString());
      if (filter.search) params = params.set('search', filter.search);
    }
    return this.http.get<PagedResponse<Project>>(`${this.baseUrl}/projects`, { params });
  }

  getFeaturedProjects(): Observable<Project[]> {
    return this.http.get<Project[]>(`${this.baseUrl}/projects/featured`);
  }

  getProjectBySlug(slug: string): Observable<Project> {
    return this.http.get<Project>(`${this.baseUrl}/projects/${slug}`);
  }

  getTestimonials(): Observable<PagedResponse<Testimonial>> {
    return this.http.get<PagedResponse<Testimonial>>(`${this.baseUrl}/testimonials`);
  }

  getFeaturedTestimonials(): Observable<Testimonial[]> {
    return this.http.get<Testimonial[]>(`${this.baseUrl}/testimonials/featured`);
  }

  // Admin CRUD — Projects
  createProject(req: CreateProjectRequest): Observable<ApiResponse<Project>> {
    return this.http.post<ApiResponse<Project>>(`${this.baseUrl}/projects`, req);
  }

  updateProject(id: number, req: Partial<CreateProjectRequest>): Observable<ApiResponse<Project>> {
    return this.http.put<ApiResponse<Project>>(`${this.baseUrl}/projects/${id}`, req);
  }

  deleteProject(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/projects/${id}`);
  }

  toggleFeatured(id: number): Observable<ApiResponse<Project>> {
    return this.http.patch<ApiResponse<Project>>(
      `${this.baseUrl}/projects/${id}/featured`,
      {}
    );
  }

  // Admin CRUD — Testimonials
  createTestimonial(req: Partial<Testimonial>): Observable<ApiResponse<Testimonial>> {
    return this.http.post<ApiResponse<Testimonial>>(`${this.baseUrl}/testimonials`, req);
  }

  updateTestimonial(id: number, req: Partial<Testimonial>): Observable<ApiResponse<Testimonial>> {
    return this.http.put<ApiResponse<Testimonial>>(`${this.baseUrl}/testimonials/${id}`, req);
  }

  deleteTestimonial(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/testimonials/${id}`);
  }

  approveTestimonial(id: number): Observable<ApiResponse<Testimonial>> {
    return this.http.patch<ApiResponse<Testimonial>>(
      `${this.baseUrl}/testimonials/${id}/approve`,
      {}
    );
  }

  getAllProjectsAdmin(filter?: ProjectFilter): Observable<PagedResponse<Project>> {
    let params = new HttpParams();
    if (filter) {
      if (filter.page !== undefined) params = params.set('page', filter.page.toString());
      if (filter.size !== undefined) params = params.set('size', filter.size.toString());
      if (filter.category) params = params.set('category', filter.category);
      if (filter.status) params = params.set('status', filter.status);
    }
    return this.http.get<PagedResponse<Project>>(`${this.baseUrl}/admin/projects`, { params });
  }
}
