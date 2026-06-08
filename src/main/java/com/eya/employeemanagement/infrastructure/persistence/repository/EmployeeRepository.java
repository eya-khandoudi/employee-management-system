package com.eya.employeemanagement.infrastructure.persistence.repository;

import com.eya.employeemanagement.domain.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByUser_Id(Long userId);

    long countByDepartment_Id(Long departmentId);

    @Query("""
            SELECT e FROM Employee e
            WHERE (:q IS NULL OR :q = ''
                OR LOWER(CONCAT(CONCAT(e.firstName, ' '), e.lastName)) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(e.workEmail) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(e.jobTitle) LIKE LOWER(CONCAT('%', :q, '%')))
            AND (:departmentId IS NULL OR e.department.id = :departmentId)
            """)
    Page<Employee> search(@Param("q") String q, @Param("departmentId") Long departmentId, Pageable pageable);
}
