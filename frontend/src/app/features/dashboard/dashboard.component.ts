import { Component, inject, OnInit } from '@angular/core';
import { KeyValuePipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { DashboardResponse } from './dashboard.models';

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
        const normalized: DashboardResponse = {
          ...d,
          leavesByMonth: (d.leavesByMonth ?? []).map((x) => ({
            month: x.month,
            count: Number(x.count) || 0,
          })),
        };

        this.data = normalized;
        this.maxBar = Math.max(1, ...normalized.leavesByMonth.map((x) => x.count));
      },
      error: (err) => {
        this.error = err.error?.error ?? 'Failed to load dashboard';
      },
    });
  }

  formatMonth(ym: string): string {
    const [y, m] = ym.split('-');
    if (!y || !m) {
      return ym;
    }
    const date = new Date(Number(y), Number(m) - 1, 1);
    return date.toLocaleDateString(undefined, { month: 'short', year: '2-digit' });
  }

  barHeight(count: number | string): string {
    const c = Number(count) || 0;
    if (c <= 0) {
      return '4px';
    }
    const maxPx = 160;
    const px = Math.max(8, Math.round((c / this.maxBar) * maxPx));
    return `${px}px`;
  }
}
