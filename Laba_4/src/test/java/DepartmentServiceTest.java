package com.example.service;

import com.example.model.Department;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class DepartmentServiceTest {
    private DepartmentService departmentService;

    @BeforeEach
    void setUp() {
        departmentService = new DepartmentService();
    }

    @Test
    void testGetOrCreateDepartment_NewDepartment_CreatesWithIncrementalId() {
        Department dept1 = departmentService.getOrCreateDepartment("IT");
        Department dept2 = departmentService.getOrCreateDepartment("HR");
        Department dept3 = departmentService.getOrCreateDepartment("Finance");

        assertThat(dept1.getId()).isEqualTo(1);
        assertThat(dept2.getId()).isEqualTo(2);
        assertThat(dept3.getId()).isEqualTo(3);

        assertThat(dept1.getName()).isEqualTo("IT");
        assertThat(dept2.getName()).isEqualTo("HR");
        assertThat(dept3.getName()).isEqualTo("Finance");
    }

    @Test
    void testGetOrCreateDepartment_NullName_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> departmentService.getOrCreateDepartment(null));
    }

    @Test
    void testGetOrCreateDepartment_EmptyName_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> departmentService.getOrCreateDepartment("   "));
    }
}