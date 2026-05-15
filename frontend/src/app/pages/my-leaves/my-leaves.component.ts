import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface LeaveResponse {
  id: number;
  startDate: string;
  endDate: string;
  reason: string | null;
  status: string;
  adminComment: string | null;
}

@Component({
  selector: 'app-my-leaves',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './my-leaves.component.html',
  styleUrl: './my-leaves.component.scss',
})
export class MyLeavesComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);

  list: LeaveResponse[] = [];
  error: string | null = null;

  form = this.fb.nonNullable.group({
    startDate: ['', Validators.required],
    endDate: ['', Validators.required],
    reason: [''],
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.error = null;
    this.http.get<LeaveResponse[]>(`${environment.apiUrl}/api/me/leaves`).subscribe({
      next: (l) => (this.list = l),
      error: (err) => (this.error = err.error?.error ?? 'Failed to load leaves'),
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.http
      .post(`${environment.apiUrl}/api/me/leaves`, {
        startDate: v.startDate,
        endDate: v.endDate,
        reason: v.reason || null,
      })
      .subscribe({
        next: () => {
          this.form.reset({ startDate: '', endDate: '', reason: '' });
          this.load();
        },
        error: (err) => (this.error = err.error?.error ?? 'Request failed'),
      });
  }
}
