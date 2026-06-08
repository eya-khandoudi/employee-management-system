export interface EmployeeResponse {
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

export interface DepartmentOption {
  id: number;
  name: string;
}
