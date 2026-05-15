package com.eya.employeemanagement.service;

import com.eya.employeemanagement.domain.LeaveRequest;
import com.eya.employeemanagement.domain.LeaveStatus;
import com.eya.employeemanagement.dto.DashboardResponse;
import com.eya.employeemanagement.repository.DepartmentRepository;
import com.eya.employeemanagement.repository.EmployeeRepository;
import com.eya.employeemanagement.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    @Transactional(readOnly = true)
    public DashboardResponse summary() {
        Map<String, Long> summary = new HashMap<>();
        summary.put("totalEmployees", employeeRepository.count());
        summary.put("totalDepartments", departmentRepository.count());
        summary.put("pendingLeaves", leaveRequestRepository.countByStatus(LeaveStatus.PENDING));
        summary.put("approvedLeaves", leaveRequestRepository.countByStatus(LeaveStatus.APPROVED));
        summary.put("rejectedLeaves", leaveRequestRepository.countByStatus(LeaveStatus.REJECTED));

        List<Map<String, Object>> chart = leavesByLastSixMonths();
        return DashboardResponse.builder().summary(summary).leavesByMonth(chart).build();
    }

    private List<Map<String, Object>> leavesByLastSixMonths() {
        List<LeaveRequest> all = leaveRequestRepository.findAll();
        YearMonth end = YearMonth.now(ZoneId.systemDefault());
        List<Map<String, Object>> rows = new ArrayList<>();
        ZoneId z = ZoneId.systemDefault();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            long count =
                    all.stream()
                            .filter(r -> YearMonth.from(r.getCreatedAt().atZone(z)).equals(ym))
                            .count();
            Map<String, Object> row = new HashMap<>();
            row.put("month", ym.toString());
            row.put("count", count);
            rows.add(row);
        }
        return rows;
    }
}
