import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface DepartmentResponse {
  id: number;
  name: string;
  description: string | null;
  employeeCount: number;
}

@Component({
  selector: 'app-departments',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './departments.component.html',
  styleUrl: './departments.component.scss',
})
export class DepartmentsComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);

  list: DepartmentResponse[] = [];
  error: string | null = null;

  form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    description: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.error = null;
    this.http.get<DepartmentResponse[]>(`${environment.apiUrl}/api/admin/departments`).subscribe({
      next: (d) => (this.list = d),
      error: (err) => (this.error = err.error?.error ?? 'Failed to load departments'),
    });
  }

  create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.http
      .post<DepartmentResponse>(`${environment.apiUrl}/api/admin/departments`, {
        name: v.name,
        description: v.description || null,
      })
      .subscribe({
        next: () => {
          this.form.reset({ name: '', description: '' });
          this.load();
        },
        error: (err) => (this.error = err.error?.error ?? 'Create failed'),
      });
  }

  remove(id: number): void {
    if (!confirm('Delete department?')) return;
    this.http.delete(`${environment.apiUrl}/api/admin/departments/${id}`).subscribe({
      next: () => this.load(),
      error: (err) => (this.error = err.error?.error ?? 'Delete failed'),
    });
  }
}
