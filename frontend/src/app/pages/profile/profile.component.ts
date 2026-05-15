import { Component, inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface EmployeeResponse {
  id: number;
  firstName: string;
  lastName: string;
  workEmail: string | null;
  phone: string | null;
  jobTitle: string | null;
  hireDate: string | null;
  departmentName: string | null;
  profileImageUrl: string | null;
}

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.scss',
})
export class ProfileComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);

  readonly apiUrl = environment.apiUrl;

  profile: EmployeeResponse | null = null;
  error: string | null = null;

  form = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    phone: [''],
    jobTitle: [''],
  });

  ngOnInit(): void {
    this.http.get<EmployeeResponse>(`${environment.apiUrl}/api/me/profile`).subscribe({
      next: (p) => {
        this.profile = p;
        this.form.patchValue({
          firstName: p.firstName,
          lastName: p.lastName,
          phone: p.phone ?? '',
          jobTitle: p.jobTitle ?? '',
        });
      },
      error: (err) => (this.error = err.error?.error ?? 'Could not load profile'),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.http
      .put<EmployeeResponse>(`${environment.apiUrl}/api/me/profile`, {
        firstName: v.firstName,
        lastName: v.lastName,
        phone: v.phone || null,
        jobTitle: v.jobTitle || null,
      })
      .subscribe({
        next: (p) => (this.profile = p),
        error: (err) => (this.error = err.error?.error ?? 'Update failed'),
      });
  }

  upload(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const fd = new FormData();
    fd.append('file', file);
    this.http
      .post<EmployeeResponse>(`${environment.apiUrl}/api/me/profile-picture`, fd)
      .subscribe({
        next: (p) => (this.profile = p),
        error: (err) => (this.error = err.error?.error ?? 'Upload failed'),
      });
  }
}
