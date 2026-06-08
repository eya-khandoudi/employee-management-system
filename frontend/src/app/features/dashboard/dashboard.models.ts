export interface LeavesByMonth {
  month: string;
  count: number;
}

export interface DashboardResponse {
  summary: Record<string, number>;
  leavesByMonth: LeavesByMonth[];
}
