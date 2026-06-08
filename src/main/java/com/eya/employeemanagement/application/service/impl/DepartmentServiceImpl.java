package com.eya.employeemanagement.application.service.impl;

import com.eya.employeemanagement.domain.entity.Department;
import com.eya.employeemanagement.presentation.dto.DepartmentRequest;
import com.eya.employeemanagement.presentation.dto.DepartmentResponse;
import com.eya.employeemanagement.infrastructure.persistence.repository.DepartmentRepository;
import com.eya.employeemanagement.infrastructure.persistence.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eya.employeemanagement.application.service.DepartmentService;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listAll() {
        return departmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse get(Long id) {
        Department d = find(id);
        return toResponse(d);
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest req) {
        String name = req.getName().trim();
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Department name already exists");
        }
        Department d =
                Department.builder().name(name).description(req.getDescription()).build();
        return toResponse(departmentRepository.save(d));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest req) {
        Department d = find(id);
        String name = req.getName().trim();
        departmentRepository
                .findByNameIgnoreCase(name)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(
                        other -> {
                            throw new IllegalArgumentException("Department name already exists");
                        });
        d.setName(name);
        d.setDescription(req.getDescription());
        return toResponse(departmentRepository.save(d));
    }

    @Transactional
    public void delete(Long id) {
        if (employeeRepository.countByDepartment_Id(id) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Cannot delete department with assigned employees");
        }
        departmentRepository.deleteById(id);
    }

    private Department find(Long id) {
        return departmentRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
    }

    private DepartmentResponse toResponse(Department d) {
        long count = employeeRepository.countByDepartment_Id(d.getId());
        return DepartmentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .employeeCount(count)
                .build();
    }
}
