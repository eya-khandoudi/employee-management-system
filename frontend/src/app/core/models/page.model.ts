/** Spring Data page shape (shared across list endpoints). */
export interface Page<T> {
  content: T[];
  totalElements: number;
  number: number;
  size: number;
}
