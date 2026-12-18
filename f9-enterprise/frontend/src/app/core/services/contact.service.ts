import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ContactRequest, ContactResponse, UpdateInquiry, InquiryStats, PagedResponse } from '../models/contact.models';
import { ApiResponse } from '../models/auth.models';

@Injectable({ providedIn: 'root' })
export class ContactService {
  private api = `${environment.apiUrl}/contact`;

  constructor(private http: HttpClient) {}

  submitInquiry(req: ContactRequest): Observable<ApiResponse<ContactResponse>> {
    return this.http.post<ApiResponse<ContactResponse>>(`${this.api}/inquiries`, req);
  }

  getInquiries(page = 0, size = 10, status?: string): Observable<ApiResponse<PagedResponse<ContactResponse>>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (status) params = params.set('status', status);
    return this.http.get<ApiResponse<PagedResponse<ContactResponse>>>(`${this.api}/inquiries`, { params });
  }

  getInquiryById(id: number): Observable<ApiResponse<ContactResponse>> {
    return this.http.get<ApiResponse<ContactResponse>>(`${this.api}/inquiries/${id}`);
  }

  updateInquiry(id: number, dto: UpdateInquiry): Observable<ApiResponse<ContactResponse>> {
    return this.http.put<ApiResponse<ContactResponse>>(`${this.api}/inquiries/${id}`, dto);
  }

  deleteInquiry(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.api}/inquiries/${id}`);
  }

  getStats(): Observable<ApiResponse<InquiryStats>> {
    return this.http.get<ApiResponse<InquiryStats>>(`${this.api}/inquiries/stats`);
  }

  getServices(): Observable<string[]> {
    return this.http.get<string[]>(`${this.api}/services`);
  }
}
