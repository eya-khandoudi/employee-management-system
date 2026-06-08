export type LeaveStatus = 'PENDING' | 'APPROVED' | 'REJECTED';

export interface LeaveResponse {
  id: number;
  employeeId?: number;
  employeeName?: string;
  startDate: string;
  endDate: string;
  reason: string | null;
  status: LeaveStatus | string;
  adminComment: string | null;
}
