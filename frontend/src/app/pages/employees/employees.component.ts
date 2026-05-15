import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface EmployeeResponse {
  id: number;
  firstName: string;
  lastName: string;
  workEmail: string | null;
  phone: string | null;
  jobTitle: string | null;
  hireDate: string | null;
  departmentId: number | null;
  departmentName: string | null;
  profileImageUrl: string | null;
}

interface DepartmentResponse {
  id: number;
  name: string;
}

interface Page<T> {
  content: T[];
  totalElements: number;
  number: number;
  size: number;
}

@Component({
  selector: 'app-employees',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './employees.component.html',
  styleUrl: './employees.component.scss',
})
export class EmployeesComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);

  departments: DepartmentResponse[] = [];
  page: Page<EmployeeResponse> | null = null;
  error: string | null = null;
  creating = false;

  filters = this.fb.nonNullable.group({
    search: [''],
    departmentId: [null as number | null],
    page: [0],
    size: [10],
  });

  createForm = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    workEmail: [''],
    phone: [''],
    jobTitle: [''],
    hireDate: [''],
    departmentId: [null as number | null],
    accountEmail: [''],
    accountPassword: [''],
  });

  ngOnInit(): void {
    this.loadDepartments();
    this.load();
  }

  loadDepartments(): void {
    this.http.get<DepartmentResponse[]>(`${environment.apiUrl}/api/admin/departments`).subscribe({
      next: (d) => (this.departments = d),
    });
  }

  load(): void {
    this.error = null;
    const f = this.filters.getRawValue();
    let params = new HttpParams().set('page', f.page).set('size', f.size);
    if (f.search?.trim()) {
      params = params.set('search', f.search.trim());
    }
    if (f.departmentId != null) {
      params = params.set('departmentId', f.departmentId);
    }
    this.http.get<Page<EmployeeResponse>>(`${environment.apiUrl}/api/admin/employees`, { params }).subscribe({
      next: (p) => (this.page = p),
      error: (err) => (this.error = err.error?.error ?? 'Failed to load employees'),
    });
  }

  prev(): void {
    const p = this.filters.get('page')!.value;
    if (p > 0) {
      this.filters.patchValue({ page: p - 1 });
      this.load();
    }
  }

  next(): void {
    if (!this.page) return;
    const last = Math.ceil(this.page.totalElements / this.page.size) - 1;
    const p = this.filters.get('page')!.value;
    if (p < last) {
      this.filters.patchValue({ page: p + 1 });
      this.load();
    }
  }

  create(): void {
    if (this.creating) {
      return;
    }
    this.error = null;
    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }
    const v = this.createForm.getRawValue();
    const body: Record<string, unknown> = {
      firstName: v.firstName,
      lastName: v.lastName,
      workEmail: v.workEmail || null,
      phone: v.phone || null,
      jobTitle: v.jobTitle || null,
      hireDate: v.hireDate || null,
      departmentId: v.departmentId,
      accountEmail: v.accountEmail || null,
      accountPassword: v.accountPassword || null,
    };
    this.creating = true;
    this.http.post<EmployeeResponse>(`${environment.apiUrl}/api/admin/employees`, body).subscribe({
      next: () => {
        this.createForm.reset({
          firstName: '',
          lastName: '',
          workEmail: '',
          phone: '',
          jobTitle: '',
          hireDate: '',
          departmentId: null,
          accountEmail: '',
          accountPassword: '',
        });
        this.load();
      },
      error: (err) => (this.error = err.error?.error ?? 'Create failed'),
      complete: () => (this.creating = false),
    });
  }

  delete(id: number): void {
    if (!confirm('Delete this employee?')) return;
    this.http.delete(`${environment.apiUrl}/api/admin/employees/${id}`).subscribe({
      next: () => this.load(),
      error: (err) => (this.error = err.error?.error ?? 'Delete failed'),
    });
  }

  lastPage(): number {
    if (!this.page || this.page.totalElements === 0) {
      return 1;
    }
    return Math.ceil(this.page.totalElements / this.page.size);
  }
}
