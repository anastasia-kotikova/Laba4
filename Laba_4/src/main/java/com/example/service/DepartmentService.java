package com.example.service;

import com.example.model.Department;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class DepartmentService {
    private final Map<String, Department> departmentCache = new HashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public Department getOrCreateDepartment(String departmentName) {
        if (departmentName == null || departmentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be null or empty");
        }

        String normalizedName = departmentName.trim();
        return departmentCache.computeIfAbsent(normalizedName,
                name -> new Department(idCounter.getAndIncrement(), name));
    }

    public Map<String, Department> getDepartmentCache() {
        return new HashMap<>(departmentCache);
    }
}