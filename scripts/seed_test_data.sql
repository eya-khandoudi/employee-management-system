-- One-time test seed for Employee Management System (PostgreSQL)
-- Inserts 5 departments, 100 employees, and 200 leave requests.
-- Safety: script aborts if employees/departments/leaves already contain data.

BEGIN;

DO $$
DECLARE
  departments_count BIGINT;
  employees_count BIGINT;
  leaves_count BIGINT;
BEGIN
  SELECT COUNT(*) INTO departments_count FROM departments;
  SELECT COUNT(*) INTO employees_count FROM employees;
  SELECT COUNT(*) INTO leaves_count FROM leave_requests;

  IF departments_count > 0 OR employees_count > 0 OR leaves_count > 0 THEN
    RAISE EXCEPTION 'Seed aborted: expected empty tables, got departments=%, employees=%, leave_requests=%',
      departments_count, employees_count, leaves_count;
  END IF;
END $$;

INSERT INTO departments (name, description)
VALUES
  ('Human Resources', 'HR operations and employee relations'),
  ('Engineering', 'Software development and platform team'),
  ('Finance', 'Accounting, budget and payroll'),
  ('Sales', 'Customer acquisition and account management'),
  ('Operations', 'Internal operations and support');

WITH dept_ids AS (
  SELECT ARRAY_AGG(id ORDER BY id) AS ids
  FROM departments
),
gen AS (
  SELECT gs AS n
  FROM generate_series(1, 100) gs
)
INSERT INTO employees (
  first_name,
  last_name,
  work_email,
  phone,
  job_title,
  hire_date,
  department_id,
  user_id,
  profile_image_path
)
SELECT
  'Employee' || n,
  'Test' || n,
  'employee' || LPAD(n::text, 3, '0') || '@company.test',
  '+216' || LPAD((70000000 + n)::text, 8, '0'),
  CASE
    WHEN n % 6 = 0 THEN 'Software Engineer'
    WHEN n % 6 = 1 THEN 'HR Specialist'
    WHEN n % 6 = 2 THEN 'Accountant'
    WHEN n % 6 = 3 THEN 'Sales Executive'
    WHEN n % 6 = 4 THEN 'Operations Analyst'
    ELSE 'Team Lead'
  END,
  CURRENT_DATE - (((n * 11) % 1600)::int),
  (SELECT ids[((n - 1) % 5) + 1] FROM dept_ids),
  NULL,
  NULL
FROM gen;

WITH base AS (
  SELECT
    e.id AS employee_id,
    req,
    (CURRENT_DATE - (((e.id + req * 2) % 40)::int)) AS start_date,
    ((e.id + req) % 3) AS status_code,
    NOW() - (((e.id + req) % 30) || ' days')::interval AS created_at
  FROM employees e
  CROSS JOIN generate_series(1, 2) AS req
)
INSERT INTO leave_requests (
  employee_id,
  start_date,
  end_date,
  reason,
  status,
  admin_comment,
  created_at,
  reviewed_at
)
SELECT
  employee_id,
  start_date,
  start_date + ((((employee_id + req) % 5) + 1)::int),
  'Seeded leave request #' || req || ' for employee ' || employee_id,
  CASE
    WHEN status_code = 0 THEN 'PENDING'
    WHEN status_code = 1 THEN 'APPROVED'
    ELSE 'REJECTED'
  END,
  CASE
    WHEN status_code = 0 THEN NULL
    WHEN status_code = 1 THEN 'Approved during seed generation'
    ELSE 'Rejected during seed generation'
  END,
  created_at,
  CASE
    WHEN status_code = 0 THEN NULL
    ELSE created_at + INTERVAL '1 day'
  END
FROM base;

COMMIT;

SELECT
  (SELECT COUNT(*) FROM departments) AS departments,
  (SELECT COUNT(*) FROM employees) AS employees,
  (SELECT COUNT(*) FROM leave_requests) AS leave_requests;

