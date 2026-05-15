import { Component, inject, OnInit } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface DashboardResponse {
  summary: Record<string, number>;
  leavesByMonth: { month: string; count: number }[];
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [KeyValuePipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly http = inject(HttpClient);

  data: DashboardResponse | null = null;
  error: string | null = null;
  maxBar = 1;

  ngOnInit(): void {
    this.http.get<DashboardResponse>(`${environment.apiUrl}/api/admin/dashboard`).subscribe({
      next: (d) => {
        this.data = d;
        const max = Math.max(1, ...d.leavesByMonth.map((x) => x.count));
        this.maxBar = max;
      },
      error: (err) => {
        this.error = err.error?.error ?? 'Failed to load dashboard';
      },
    });
  }

  barHeight(count: number): string {
    return `${Math.round((count / this.maxBar) * 100)}%`;
  }
}
