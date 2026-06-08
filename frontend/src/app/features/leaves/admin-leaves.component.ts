import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { LeaveResponse, LeaveStatus } from './leaves.models';

@Component({
  selector: 'app-admin-leaves',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './admin-leaves.component.html',
  styleUrl: './admin-leaves.component.scss',
})
export class AdminLeavesComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);

  page: Page<LeaveResponse> | null = null;
  error: string | null = null;

  filters = this.fb.nonNullable.group({
    status: ['' as '' | LeaveStatus],
    page: [0],
    size: [20],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.error = null;
    const f = this.filters.getRawValue();
    let params = new HttpParams().set('page', f.page).set('size', f.size);
    if (f.status) {
      params = params.set('status', f.status);
    }
    this.http.get<Page<LeaveResponse>>(`${environment.apiUrl}/api/admin/leaves`, { params }).subscribe({
      next: (p) => (this.page = p),
      error: (err) => (this.error = err.error?.error ?? 'Failed to load leaves'),
    });
  }

  approve(id: number): void {
    this.http.patch<LeaveResponse>(`${environment.apiUrl}/api/admin/leaves/${id}/approve`, {}).subscribe({
      next: () => this.load(),
      error: (err) => (this.error = err.error?.error ?? 'Approve failed'),
    });
  }

  reject(id: number): void {
    this.http.patch<LeaveResponse>(`${environment.apiUrl}/api/admin/leaves/${id}/reject`, {}).subscribe({
      next: () => this.load(),
      error: (err) => (this.error = err.error?.error ?? 'Reject failed'),
    });
  }
}
